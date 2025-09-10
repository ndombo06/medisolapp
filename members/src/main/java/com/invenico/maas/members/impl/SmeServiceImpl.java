package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;
import com.invenico.maas.members.dto.request.ApproveSmeRequest;
import com.invenico.maas.members.dto.request.SmeRequestDto;
import com.invenico.maas.members.dto.request.UpgradeMemberToSmeRequest;
import com.invenico.maas.members.dto.response.SmeResponse;
import com.invenico.maas.members.enums.SmeStatus;
import com.invenico.maas.members.events.CreateSmeInvoiceEvent;
import com.invenico.maas.members.mappers.SmeMapper;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.SmeMember;
import com.invenico.maas.members.model.SubscriptionDetails;
import com.invenico.maas.members.repository.SmeRepository;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.SmeService;
import com.invenico.maas.members.utils.BillingCycleUtil;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.service.GroupService;
import com.invenico.maas.usermanager.service.UserService;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import static com.invenico.maas.commons.BeanValidator.validate;

@Service
@RequiredArgsConstructor
public class SmeServiceImpl implements SmeService {

    private final SmeRepository smeRepository;
    private final GroupService groupService;
    private final UserService userService;
    private final AuthenticatedUserUtil authenticatedUserUtil;
    private final SmeMapper smeMapper;
    private final MemberService memberService;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public SmeResponse registerSme(SmeRequestDto request) {
        validate(request);

        final Member member = memberService.createSmeMember(request);

        final SmeMember smeMember = smeMapper.map(request);
        smeMember.setId(UUID.randomUUID().toString());
        smeMember.setVendorStatus(SmeStatus.PAYMENT_PENDING);
        smeMember.setMember(member);

        final SmeMember updatedSme = smeRepository.save(smeMember);
        applicationEventPublisher.publishEvent(new CreateSmeInvoiceEvent(this, member));

        return smeMapper.map(updatedSme);
    }

    @Override
    public SmeResponse approveSme(ApproveSmeRequest request) {
        validate(request);
        final SmeMember smeMember = smeRepository.findById(request.getSmeId())
                .orElseThrow(() -> new RecordNotFoundException("SME account details not found"));

        if (smeMember.getVendorStatus() == SmeStatus.ACTIVE) {
            throw new InvalidRequestException("SME account has already been approved");
        }

        if (smeMember.getVendorStatus() == SmeStatus.PAYMENT_PENDING) {
            throw new InvalidRequestException("Payment has not been made yet");
        }

        smeMember.setVendorStatus(request.isApproved() ? SmeStatus.ACTIVE : SmeStatus.REJECTED);
        smeMember.setRemarks(request.getRemarks());
        smeMember.setApprovalDate(LocalDateTime.now());

        return smeMapper.map(smeRepository.save(smeMember));
    }

    @Override
    public SmeResponse getSmeById(String id) {
        final SmeMember smeMember = smeRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("SME details not found"));
        return smeMapper.map(smeMember);
    }

    @Override
    public Page<SmeResponse> getAllSmes(Pageable pageable, String search) {
        if (Objects.isNull(search)) {
            return this.smeRepository.findAll(pageable)
                    .map(smeMapper::map);
        } else {
            Specification<SmeMember> spec = (new CustomSpecificationTemplateImplBuilder<SmeMember>())
                    .buildSpecification(search);
            return this.smeRepository.findAll(spec, pageable)
                    .map(smeMapper::map);
        }
    }

    @Override
    public void updateSmeStatus(final String id, final SmeStatus smeStatus) {
        final SmeMember smeMember = smeRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("SME details not found"));
        smeMember.setVendorStatus(smeStatus);
        smeRepository.save(smeMember);
    }

    @Override
    public SmeResponse upgradeToSme(final UpgradeMemberToSmeRequest request) {
        validate(request);

        final String username = authenticatedUserUtil.getUsername();
        final Member member = memberService.findMemberByMemberNumber(username);

        final boolean memberExists = smeRepository.existsByMember(member);

        if (memberExists) {
            throw new InvalidRequestException("Member already upgraded to a SME");
        }

        // Assign vendor group to user
        final Group smeGroup = groupService.findByName(SystemGroups.SME.name());
        userService.addUserToGroup(username, smeGroup);

        // Create vendor entity
        final SmeMember smeMember = smeMapper.map(request);
        smeMember.setMember(member);
        smeMember.setId(UUID.randomUUID().toString());
        smeMember.setVendorStatus(SmeStatus.PAYMENT_PENDING);

        final SmeMember updatedSmeMember = smeRepository.save(smeMember);

        return smeMapper.map(updatedSmeMember);
    }

    @Override
    public SmeMember findByMemberId(Long memberId) {
         return smeRepository.findByMemberId(memberId)
                .orElseThrow(() -> new RecordNotFoundException("SME details not found"));
    }

    @Override
    public SmeStatus findSmeStatus(String memberNumber) {
        return smeRepository.findSmeStatus(memberNumber);
    }

    @Override
    public void updateSubscription(final String id, final String periodBilled) {
        final SmeMember smeMember = smeRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("SME details not found"));
        final LocalDate[] datRange = BillingCycleUtil.getBillingPeriodRangeFromKey(periodBilled);

        final SubscriptionDetails sub = new SubscriptionDetails();
        sub.setStartDate(datRange[0]);
        sub.setEndDate(datRange[1]);
        sub.setCurrentBillingPeriod(periodBilled);

        smeMember.setSubscription(sub);

        smeRepository.save(smeMember);
    }
}