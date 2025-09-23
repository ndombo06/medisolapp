package com.invenico.maas.members.impl;

import com.invenico.maas.commons.BeanValidator;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.commons.PasswordGenerator;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;
import com.invenico.maas.commons.utils.MobileNumberUtil;
import com.invenico.maas.members.dto.request.*;
import com.invenico.maas.members.dto.response.*;
import com.invenico.maas.members.enums.*;
import com.invenico.maas.members.events.*;
import com.invenico.maas.members.mappers.MemberMapper;
import com.invenico.maas.members.model.*;
import com.invenico.maas.members.repository.AgentRepository;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.repository.SmeRepository;
import com.invenico.maas.members.service.*;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.GroupService;
import com.invenico.maas.usermanager.service.UserService;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;
import static com.invenico.maas.members.enums.Gender.MALE;
import static com.invenico.maas.members.enums.PlanType.SCHEME_B;
import static com.invenico.maas.members.enums.Relationship.SELF;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;

    private final PlanService planService;

    private final ServiceProviderService serviceProviderService;

    private final GroupService groupService;

    private final UserService userService;

    private final AuthenticatedUserUtil authenticatedUserUtil;

    private final MemberMapper memberMapper;

    private final EntityManager em;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final AgentRepository agentRepository;

    private final SmeRepository smeRepository;

    private final WalletService walletService;

    @Override
    public Member save(Member member) {
        return memberRepository.save(member);
    }

    @Override
    @Transactional
    public MemberResponse createMember(final CreateMemberRequest request) {
        validate(request);

        if (memberRepository.existsByIdNumber(request.getIdNumber())) {
            throw new InvalidRequestException("Member with National ID " + request.getIdNumber() + " already exists");
        }

        final String mobileNumber = getMobileNumber(request.getMobileNumber());

        val plan = planService.findById(request.getPlanId());

        validatePlan(plan, request.getGender());

        val serviceProvider = serviceProviderService.findById(request.getServiceProviderId());

        final Member member = mapToEntity(request, Member.class);

        member.setMobileNumber(mobileNumber);
        member.setPlan(plan);
        member.setStatus(MemberStatus.PAYMENT_PENDING);
        member.setJoinDate(LocalDate.now());
        member.setServiceProvider(serviceProvider);
        member.setMemberNumber(generateMemberNumber());
        member.setRelationship(SELF);
        val persistedMember = memberRepository.save(member);

        final User user = createUserAccount(persistedMember, SystemGroups.MEMBER);
        persistedMember.setUser(user);
        final Member updateMember = memberRepository.save(persistedMember);

        applicationEventPublisher.publishEvent(new CreateInvoiceEvent(this, updateMember,
                InvoiceType.MEMBER_PRIMARY));

        walletService.register(updateMember);

        return memberMapper.toResponse(updateMember);
    }

    private String getMobileNumber(final String mobile) {
        String mobileNumber = null;
        if (mobile != null) {
             mobileNumber = MobileNumberUtil.formatAndValidate(mobile);
            final boolean phoneNumberExists = memberRepository.existsByMobileNumber(mobileNumber);
            if (phoneNumberExists) {
                throw new InvalidRequestException("MobileNumber " + mobileNumber + " already exists");
            }
        }
        return mobileNumber;
    }

    @Override
    public MemberResponse findMemberProfile() {
        final String memberNumber = authenticatedUserUtil.getUsername();

        final Member member = memberRepository.findByMemberNumber(memberNumber)
                .orElseThrow(() -> new RecordNotFoundException("Member profile not found"));

        final Optional<SmeMember> smeMember = smeRepository.findByMemberId(member.getId());

        if (smeMember.isPresent()) {
            return memberMapper.toResponse(member, smeMember.get());
        }

        return memberMapper.toResponse(member);
    }

    @Override
    public List<MemberProfileResponse> searchMember(String keyword) {
        final List<Member> members = memberRepository.findMemberNative(keyword);
        final List<MemberProfileResponse> responses = members.stream()
                .map(memberMapper::map)
                .toList();

        final Set<Long> planIds = members.stream()
                .map(r -> r.getPlan().getId())
                .collect(Collectors.toSet());

        final Map<Long, List<BenefitSummary>> benefitsByPlan = planService.findAllPlanBenefitsByPlanId(planIds)
                .stream()
                .collect(Collectors.groupingBy(
                        PlanBenefitResponse::getPlanId,
                        Collectors.mapping(b -> new BenefitSummary(b.getBenefit().getName()), Collectors.toList())
                ));

        responses.forEach(resp -> {
            Long planId = resp.getPlan().getId();
            resp.setBenefits(benefitsByPlan.getOrDefault(planId, Collections.emptyList()));
        });

        return responses;
    }

    @Override
    public Page<MemberResponse> findMembersByServiceProvider(final PageRequest pageRequest) {
        final String username = authenticatedUserUtil.getUsername();
        final User user = userService.findByUsername(username);

        return memberRepository.findIdsByHouseholdHeadIdIsNullAndServiceProviderId(user.getServiceProviderId(),
                        pageRequest)
                .map(memberMapper::toResponse);
    }

    @Override
    public Page<MemberResponse> findAllDependentsByMemberId(PageRequest pageRequest, Long memberId) {
        return memberRepository.findAllByHouseholdHeadId(memberId, pageRequest)
                .map(memberMapper::toResponse);
    }

    @Override
    public Page<MemberResponse> findAllDependentsByMemberProfile(PageRequest pageRequest) {
        final String memberNumber = authenticatedUserUtil.getUsername();
        return memberRepository.findAllByHouseholdHeadMemberNumber(memberNumber, pageRequest)
                .map(memberMapper::toResponse);
    }

    @Override
    public Member findById(long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new RecordNotFoundException("Member details not found"));
    }

    @Override
    public Page<MemberResponse> findAll(PageRequest pageRequest) {
        return memberRepository.findIdsByHouseholdHeadIdIsNullNative(pageRequest)
                .map(memberMapper::toResponse);
    }

    @Override
    public MemberResponse addDependent(CreateDependentRequest request) {
        BeanValidator.validate(request);

        final Member householdHead = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new RecordNotFoundException("Member profile not found"));

        if (SELF != householdHead.getRelationship()) {
            throw new InvalidRequestException("Dependent members are not allowed to add dependents");
        }

        if (memberRepository.existsByIdNumber(request.getNationalId())) {
            throw new InvalidRequestException("Member with National ID " + request.getNationalId() + " already exists");
        }
        final Plan plan = (request.getPlanId() != null)
                ? planService.findById(request.getPlanId())
                : householdHead.getPlan();

        validatePlan(plan, request.getGender());

        final Address address = (request.getPhysicalAddress() != null)
                ? request.getPhysicalAddress()
                : householdHead.getPhysicalAddress();

        final Member dependent = mapToEntity(request, Member.class);

        dependent.setStatus(MemberStatus.PAYMENT_PENDING);
        dependent.setJoinDate(LocalDate.now());
        dependent.setServiceProvider(householdHead.getServiceProvider());
        dependent.setPlan(plan);
        dependent.setIdNumber(request.getNationalId());
        dependent.setPhysicalAddress(address);
        dependent.setHouseholdHead(householdHead);
        dependent.setMemberNumber(generateMemberNumber());
        dependent.setRelationship(request.getRelationship());
        final Member savedDependent = memberRepository.save(dependent);

        applicationEventPublisher.publishEvent(new CreateInvoiceEvent(this, savedDependent,
                InvoiceType.MEMBER_DEPENDENT));

        return memberMapper.toResponse(savedDependent);
    }

    @Override
    public GenericResponse addImages(final CreateMemberImagesRequest request) {
        validate(request);

        final Member householdHead = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new RecordNotFoundException("Member profile not found"));

        householdHead.setMemberImageFileName(request.getMemberImageFileName());
        householdHead.setIdBackImageFileName(request.getIdBackImageFileName());
        householdHead.setIdFrontImageFileName(request.getIdFrontImageFileName());

        memberRepository.save(householdHead);
        return new GenericResponse("Image successfully uploaded");
    }

    @Override
    public GenericResponse uploadImage(final UploadMemberImagesRequest request) {
        validate(request);

        final Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new RecordNotFoundException("Member profile not found"));

        final String fileName = request.getFileName();
        final FileTypes fileType = request.getFileType();

        switch (fileType) {
            case SELF_IMAGE -> member.setMemberImageFileName(fileName);
            case ID_BACK_IMAGE -> member.setIdBackImageFileName(fileName);
            case ID_FRONT_IMAGE -> member.setIdFrontImageFileName(fileName);
            default -> throw new InvalidRequestException("Unsupported file type: " + fileType);
        }

        memberRepository.save(member);
        return new GenericResponse("Image successfully uploaded");
    }

    @Override
    public MemberResponse registerAgentMember(final RegisterMemberRequest request) {
        validate(request);

        final String username = authenticatedUserUtil.getUsername();

        if (memberRepository.existsByIdNumber(request.getIdNumber())) {
            throw new InvalidRequestException("Member with National ID " + request.getIdNumber() + " already exists");
        }

        final String mobileNumber = getMobileNumber(request.getMobileNumber());

        val plan = planService.findById(request.getPlanId());

        validatePlan(plan, request.getGender());

        val serviceProvider = serviceProviderService.findById(request.getServiceProviderId());

        final Agent agent = agentRepository.findByUserUsername(username)
                .orElseThrow(() -> new RecordNotFoundException("Agent profile not found"));

        final Member member = mapToEntity(request, Member.class);

        member.setPlan(plan);
        member.setMobileNumber(mobileNumber);
        member.setAgent(agent);
        member.setStatus(MemberStatus.PAYMENT_PENDING);
        member.setJoinDate(LocalDate.now());
        member.setServiceProvider(serviceProvider);
        member.setMemberNumber(generateMemberNumber());
        member.setRelationship(SELF);
        val persistedMember = memberRepository.save(member);

        final User user = createUserAccount(persistedMember, SystemGroups.MEMBER);
        persistedMember.setUser(user);
        final Member updatedMember = memberRepository.save(persistedMember);

        applicationEventPublisher.publishEvent(new CreateInvoiceEvent(this, updatedMember,
                InvoiceType.MEMBER_PRIMARY));

        walletService.register(updatedMember);

        return memberMapper.toResponse(updatedMember);
    }

    @Override
    public Page<MemberResponse> findMembersByAgent(PageRequest pageRequest, String memberNumber) {
        final String username = authenticatedUserUtil.getUsername();
        final User user = userService.findByUsername(username);

        if (nonNull(memberNumber)) {
            return memberRepository.findAllByAgentUserAndMemberNumber(user, memberNumber, pageRequest)
                    .map(memberMapper::toResponse);
        }

        return memberRepository.findAllByAgentUser(user, pageRequest)
                .map(memberMapper::toResponse);
    }


    private User createUserAccount(final Member member, final SystemGroups systemGroups) {

        val group = groupService.findByName(systemGroups.name());

        final String password = PasswordGenerator.generateMemberPassword();

        final CreateClientUserRequest createClientUserRequest = new CreateClientUserRequest();
        createClientUserRequest.setUsername(member.getMemberNumber());
        createClientUserRequest.setEmail(member.getEmail());
        createClientUserRequest.setPasswordGenerated(true);
        createClientUserRequest.setConfirmPassword(password);
        createClientUserRequest.setPassword(password);
        createClientUserRequest.setName(member.getFirstName());
        createClientUserRequest.setLastName(member.getSurname());
        createClientUserRequest.setGroup(group);
        createClientUserRequest.setMobileNumber(member.getMobileNumber());

        return userService.createMemberUser(createClientUserRequest);
    }

    @Override
    public MemberResponse updateMemberStatus(UpdateStatusRequest request) {
        validate(request);

        val member = findById(request.getMemberId());

        member.setStatus(request.getMemberStatus());
        return memberMapper.toResponse(memberRepository.save(member));
    }

    @Override
    public MemberResponse updateMember(final CreateMemberRequest request) {
        validate(request);

        val member = findById(request.getId());

        val plan = planService.findById(request.getPlanId());
        member.setPlan(plan);

        val serviceProvider = serviceProviderService.findById(request.getServiceProviderId());

        member.setServiceProvider(serviceProvider);

        updateEntity(member, request);

        return memberMapper.toResponse(memberRepository.save(member));
    }

    @Override
    public Page<MemberResponse> findAllMembersByPlanId(final PageRequest pageRequest, final long planId,
                                                       final String searchQuery) {
        final Specification<Member> memberSpec =
                (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("plan").get("id"), planId);

        if (isNull(searchQuery)) {
            return this.memberRepository.findAll(memberSpec, pageRequest)
                    .map(memberMapper::toResponse);
        } else {
            Specification<Member> spec = (new CustomSpecificationTemplateImplBuilder<Member>())
                    .buildSpecification(searchQuery)
                    .and(memberSpec)
                    .and(hasRelationshipSelf());
            return this.memberRepository.findAll(spec, pageRequest)
                    .map(memberMapper::toResponse);
        }
    }

    @Override
    public Member findMemberByMemberNumber(String memberNumber) {
        return memberRepository.findByMemberNumber(memberNumber)
                .orElseThrow(() -> new RecordNotFoundException("Member profile not found"));
    }

    @Override
    public List<Member> findAllMembersByPlanId(Long planId) {
        return memberRepository.findAllByPlanId(planId);
    }

    @Override
    public void saveAll(List<Member> memberList) {
        memberRepository.saveAll(memberList);
    }

    private String generateMemberNumber() {
        em.createNativeQuery("INSERT INTO member_seq VALUES ()")
                .executeUpdate();
        final Long seq = (Long) em
                .createNativeQuery("SELECT LAST_INSERT_ID()")
                .getSingleResult();
        String prefix = LocalDate.now().minusMonths(2).format(DateTimeFormatter.ofPattern("yyyyMM"));
        return String.format("%s%06d", prefix, seq);
    }

    private void validatePlan(final Plan plan, final Gender gender) {
        if (SCHEME_B == plan.getName() && MALE == gender) {
            throw new InvalidRequestException("The member is ineligible for the selected plan");
        }
    }

    @Override
    public Member createSmeMember(final SmeRequestDto request) {
        validate(request);

        if (memberRepository.existsByIdNumber(request.getIdNumber())) {
            throw new InvalidRequestException("Member with National ID " + request.getIdNumber() + " already exists");
        }

        final String mobileNumber = getMobileNumber(request.getMobileNumber());

        val plan = planService.findById(request.getPlanId());

        validatePlan(plan, request.getGender());

        val serviceProvider = serviceProviderService.findById(request.getServiceProviderId());

        final Member member = memberMapper.map(request);

        member.setPlan(plan);
        member.setStatus(MemberStatus.PAYMENT_PENDING);
        member.setJoinDate(LocalDate.now());
        member.setServiceProvider(serviceProvider);
        member.setMemberNumber(generateMemberNumber());
        member.setRelationship(SELF);
        member.setMobileNumber(mobileNumber);

        final User user = createUserAccount(member, SystemGroups.SME);
        member.setUser(user);

        final Member updateMember = memberRepository.save(member);

        applicationEventPublisher.publishEvent(new CreateInvoiceEvent(this, updateMember,
                InvoiceType.MEMBER_PRIMARY));

        return updateMember;
    }

    @Override
    @Transactional
    public MemberResponse upgradeToIndividualMember(final DependentUpgradeRequest request) {
        validate(request);

        final Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new RecordNotFoundException("Member profile not found"));

        if (SELF == member.getRelationship()) {
            throw new InvalidRequestException("The member is already a primary member");
        }

        final String mobileNumber = getMobileNumber(request.getMobileNumber());

        applyUpgradeFields(member, request);

        final Member primaryMember = member.getHouseholdHead();
        if (primaryMember == null) {
            throw new RecordNotFoundException("Primary member profile not found");
        }

        if (request.isPrimaryMemberDeceased()) {
            handleDeceasedPrimaryMember(primaryMember, member);
        }

        final User user = createUserAccount(member, SystemGroups.SME);
        member.setUser(user);
        member.setHouseholdHead(null);
        member.setRelationship(SELF);
        member.setUpgradedFromDependent(true);
        member.setUpgradeDate(LocalDate.now());
        member.setMobileNumber(request.getMobileNumber());
        member.setMobileNumber(mobileNumber);

        final Member updatedMember = memberRepository.save(member);

        applicationEventPublisher.publishEvent(new CreateUpgradedMemberInvoiceEvent(this, updatedMember,
                primaryMember));

        return memberMapper.toResponse(updatedMember);
    }

    @Override
    public MemberResponse updateDependent(CreateDependentRequest request) {

        validate(request);

        val member = findById(request.getMemberId());

        val plan = planService.findById(request.getPlanId());
        member.setPlan(plan);

        updateEntity(member, request);

        return memberMapper.toResponse(memberRepository.save(member));
    }

    @Override
    public Page<Member> findActiveSmes(PageRequest pageRequest) {
        return memberRepository.findAllActiveSmes(pageRequest);
    }

    @Override
    public Page<Member> findAllActiveMembers(PageRequest pageRequest) {
        return memberRepository.findAllActiveMembers(pageRequest);
    }

    @Override
    public MemberStatus findMemberStatus(String memberNumber) {
        return memberRepository.findMemberStatus(memberNumber);
    }

    @Override
    public MemberResponse acceptCover(final Long memberId) {
        final Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RecordNotFoundException("Member not found"));

        if (member.getCashFuneralCover() != null) {
            throw new InvalidRequestException("Cover already accepted");
        }

        final CashFuneralCover details = new CashFuneralCover();
        details.setFuneralCoverStatus(MemberStatus.WAITING_PERIOD);
        details.setAcceptanceDate(LocalDate.now());
        details.setWaitingPeriodEnd(LocalDate.now().plusMonths(3));

        member.setCashFuneralCover(details);

        final Member persistedMember = memberRepository.save(member);

        applicationEventPublisher.publishEvent(new CreateFuneralCoverInvoiceEvent(this, persistedMember));

        return memberMapper.toResponse(persistedMember);
    }

    @Override
    public Page<MemberResponse> getMembersWithFuneralCoverByDateRange(LocalDate startDate, LocalDate endDate,
                                                                      MemberStatus status,
                                                                      int page, int size) {

        return memberRepository.findAllByFuneralCoverAcceptanceDateAndStatus(startDate, endDate, status,
                PageRequest.of(page,size))
                .map(memberMapper::toResponse);
    }

    @Override
    public Page<Member> findEnrolledFuneralCoverMembers(PageRequest pageRequest) {
        return memberRepository.findEnrolledFuneralCoverMembers(pageRequest);
    }


    private void handleDeceasedPrimaryMember(final Member primaryMember, final Member newHead) {
        primaryMember.setStatus(MemberStatus.DECEASED);
        primaryMember.setDeceasedDate(LocalDate.now()); // or get from request

        final List<Member> dependents = memberRepository.findAllByHouseholdHeadId(primaryMember.getId());
        if (!CollectionUtils.isEmpty(dependents)) {
            List<Member> updatedDependents = dependents.stream()
                    .filter(dep -> dep.getStatus() == MemberStatus.ACTIVE)
                    .peek(dep -> dep.setHouseholdHead(newHead))
                    .collect(Collectors.toList());

            memberRepository.saveAll(updatedDependents);
        }
    }

    private void applyUpgradeFields(final Member member, final DependentUpgradeRequest request) {
        if (request.getServiceProviderId() != null) {
            member.setServiceProvider(
                    serviceProviderService.findById(request.getServiceProviderId())
            );
        }
        if (request.getPlanId() != null) {
            member.setPlan(planService.findById(request.getPlanId()));
        }
        if (request.getAddress() != null) {
            member.setPhysicalAddress(request.getAddress());
        }
    }

    public static Specification<Member> hasRelationshipSelf() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("relationship"), Relationship.SELF);
    }

}
