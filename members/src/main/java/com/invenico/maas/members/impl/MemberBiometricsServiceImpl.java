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
import com.invenico.maas.members.repository.MemberBiometricsRepository;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.service.MemberBiometricsService;
import com.invenico.maas.members.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.invenico.maas.commons.BeanValidator.validate;

@Service
@RequiredArgsConstructor
public class MemberBiometricsServiceImpl implements MemberBiometricsService {

    private final MemberBiometricsRepository memberBiometricsRepository;

    private final MemberService memberService;

    private final MemberBiometricsMapper memberBiometricsMapper;

    private final MemberRepository memberRepository;

    private final BiometricAuthRepository biometricAuthRepository;

    @Override
    @Transactional
    public MemberBiometricsResponse addBiometricData(final CreateMemberBiometricDataRequest request) {

        validate(request);

        //Get the member by member number
        final Member member = memberService.findMemberByMemberNumber(request.getMemberNumber());

        final List<BiometricData> biometricData = request.getMinutiaeEnrolment();

        if (biometricData == null || biometricData.isEmpty()) {
            throw new InvalidRequestException("No biometric data provided. Please submit 5 biometric entries.");
        }
        if (biometricData.size() != 5) {
            throw new InvalidRequestException("Exactly 5 biometric data entries are required, but received " + biometricData.size() + ".");
        }

        //for each biometric data, map to the entity using memberBiometricsMapper and save using saveAll
        final List<MemberBiometrics> memberBiometricsList = biometricData.stream()
                .map(data -> {
                    final MemberBiometrics memberBiometrics = memberBiometricsMapper.map(data, member);
                    memberBiometrics.setId(UUID.randomUUID().toString());
                    return memberBiometrics;
                })
                .toList();

        final List<MemberBiometrics> savedBiometrics = memberBiometricsRepository.saveAll(memberBiometricsList);

        return memberBiometricsMapper.map(member, savedBiometrics);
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

        final boolean memberExists = memberBiometricsRepository.existsByMemberIdAndIndicatorAndData(member.getId(),
                biometricData.getIndicator(), biometricData.getData());

        if (!memberExists) {
            throw new InvalidRequestException("No matching biometric records found for member '" + request.getMemberNumber() + "'.");
        }

        final String authId = UUID.randomUUID().toString();
        final BiometricAuth biometricAuth = new BiometricAuth(authId, false, member.getMemberNumber(), biometricData);
        biometricAuthRepository.save(biometricAuth);

        final Plan plan = member.getPlan();
        final int remaining = member.getRemainingVisits();
        final int used = plan.getVisitLimit() - remaining;
        return new VerifyBiometricResponse(authId, remaining, used, plan.getVisitLimit());
    }
}
