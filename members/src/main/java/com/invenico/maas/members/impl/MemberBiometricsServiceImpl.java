package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.members.dto.request.BiometricData;
import com.invenico.maas.members.dto.request.CreateMemberBiometricDataRequest;
import com.invenico.maas.members.dto.request.VerifyMemberBiometricRequest;
import com.invenico.maas.members.dto.response.MemberBiometricsResponse;
import com.invenico.maas.members.dto.response.VerifyBiometricResponse;
import com.invenico.maas.members.mappers.MemberBiometricsMapper;
import com.invenico.maas.members.model.BiometricAuth;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.MemberBiometrics;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.repository.BiometricAuthRepository;
import com.invenico.maas.members.repository.ClinicVisitRepository;
import com.invenico.maas.members.repository.MemberBiometricsRepository;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.service.MemberBiometricsService;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.utils.BillingCycleUtil;
import com.machinezoo.sourceafis.FingerprintMatcher;
import com.machinezoo.sourceafis.FingerprintTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.invenico.maas.commons.BeanValidator.validate;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberBiometricsServiceImpl implements MemberBiometricsService {

    private final MemberBiometricsRepository memberBiometricsRepository;

    private final MemberService memberService;

    private final MemberBiometricsMapper memberBiometricsMapper;

    private final MemberRepository memberRepository;

    private final BiometricAuthRepository biometricAuthRepository;

    private final ClinicVisitRepository clinicVisitRepository;

    @Override
    @Transactional
    public MemberBiometricsResponse addBiometricData(final CreateMemberBiometricDataRequest request) {

        validate(request);

        // Get the member by member number
        final Member member = memberService.findMemberByMemberNumber(request.getMemberNumber());

        final List<BiometricData> biometricDataList = request.getMinutiaeEnrolment();

        if (biometricDataList == null || biometricDataList.isEmpty()) {
            throw new InvalidRequestException("No biometric data provided. Please submit 5 biometric entries.");
        }
        if (biometricDataList.size() != 5) {
            throw new InvalidRequestException("Exactly 5 biometric data entries are required, but received " + biometricDataList.size() + ".");
        }

        // Load existing biometrics for this member
        final List<MemberBiometrics> existingBiometrics =
                memberBiometricsRepository.findByMemberId(member.getId());

        // Build a lookup map with key = type + indicator
        final Map<String, MemberBiometrics> biometricLookup = existingBiometrics.stream()
                .collect(Collectors.toMap(
                        b -> b.getType() + ":" + b.getIndicator(),
                        Function.identity()
                ));

        // Process each biometric data entry
        final List<MemberBiometrics> memberBiometrics = biometricDataList.stream()
                .map(data -> {
                    final String key = data.getType() + ":" + data.getIndicator();
                    final MemberBiometrics existing = biometricLookup.get(key);

                    if (existing != null) {
                        existing.setData(data.getData());
                        existing.setSequenceNumber(data.getSequenceNumber());
                        return existing;
                    } else {
                        final MemberBiometrics newBiometric = memberBiometricsMapper.map(data, member);
                        newBiometric.setId(UUID.randomUUID().toString());
                        return newBiometric;
                    }
                })
                .toList();

        final List<MemberBiometrics> saved = memberBiometricsRepository.saveAll(memberBiometrics);
        return memberBiometricsMapper.map(member, saved);
    }


    @Override
    public VerifyBiometricResponse verifyBiometricData(final VerifyMemberBiometricRequest request) {
        validate(request);

        final Member member = memberRepository.findByMemberNumber(request.getMemberNumber())
                .orElseThrow(() -> new InvalidRequestException("No matching records found"));

        final BiometricData biometricData = request.getMinutiaeEnrolment();

        if (biometricData == null) {
            throw new InvalidRequestException("No biometric data provided for verification.");
        }

        log.info("---> Verify biometric data for member {} indicator {}", member.getMemberNumber(), biometricData.getIndicator());

        final List<MemberBiometrics> biometrics =
                memberBiometricsRepository.findByMemberIdAndIndicator(member.getId(), biometricData.getIndicator());

        final boolean memberExists = biometrics.stream()
                .anyMatch(biometricData1 -> match(biometricData1.getData(), biometricData.getData()));

        log.info("---> Member exists {}", memberExists);

        if (!memberExists) {
            throw new InvalidRequestException("No matching biometric records found for member '" + request.getMemberNumber() + "'.");
        }

        final String authId = UUID.randomUUID().toString();
        final BiometricAuth biometricAuth = new BiometricAuth(authId, false, member.getMemberNumber(), biometricData);
        biometricAuthRepository.save(biometricAuth);

        log.info("---> Biometric auth {} for member {}", authId, member.getMemberNumber());

        final Plan plan = member.getPlan();
        final int remaining = member.getRemainingVisits();

        final long used = getUsed(member);

        log.info("---> Plan used {} remaining {} for member {}", used, remaining, member.getMemberNumber());
        return VerifyBiometricResponse.builder()
                .availableVisits(remaining)
                .usedVisits(used)
                .authId(authId)
                .planName(plan.getName().getDesc())
                .totalPlanVisits(plan.getVisitLimit())
                .build();
    }

    private long getUsed(final Member member) {
        final LocalDate today = LocalDate.now();
        final LocalDate start = BillingCycleUtil.cycleStart(today, member.getPlan().getBillingCycle());
        final LocalDate next = BillingCycleUtil.nextCycleStart(start, member.getPlan().getBillingCycle());

        return clinicVisitRepository.countByMemberAndVisitDateBetween(
                member,
                start.atStartOfDay(),
                next.atStartOfDay()
        );
    }

    private boolean match(final String template1Base64, final String template2Base64) {
        byte[] template1Bytes = Base64.getDecoder().decode(template1Base64);
        byte[] template2Bytes = Base64.getDecoder().decode(template2Base64);

        FingerprintTemplate probe = new FingerprintTemplate(template1Bytes);
        FingerprintTemplate candidate = new FingerprintTemplate(template2Bytes);

        var matcher = new FingerprintMatcher(probe);
        double score = matcher.match(candidate);
        log.info("---> Score {}", score);
        return score > 40;
    }
}
