package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.*;
import com.invenico.maas.members.dto.response.MemberProfileResponse;
import com.invenico.maas.members.dto.response.MemberResponse;
import com.invenico.maas.members.dto.response.MemberWaitingPeriodResponse;
import com.invenico.maas.members.mappers.MemberMapper;
import com.invenico.maas.members.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/members")
public class MemberRestController {

    private final MemberService memberService;

    private final MemberMapper memberMapper;

    @PostMapping("/create")
    @PreAuthorize("hasAnyAuthority('CREATE_MEMBER', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    @Audit(resource = "Member Registration", action = "Create Member", actionType = ActionType.CREATE)
    public MemberResponse createMember(@RequestBody CreateMemberRequest request) {
        return memberService.createMember(request);
    }

    @PostMapping("/register")
    @Audit(resource = "Member Registration", action = "Create Membership", actionType = ActionType.CREATE)
    public MemberResponse registerMember(@RequestBody CreateMemberRequest request) {
        return memberService.createMember(request);
    }

    @PostMapping("/agent/register")
    @PreAuthorize("hasAnyAuthority('AGENT')")
    @Audit(resource = "Member Registration", action = "Register Member", actionType = ActionType.CREATE)
    public MemberResponse registerAgentMember(@RequestBody RegisterMemberRequest request) {
        return memberService.registerAgentMember(request);
    }

    @PostMapping("/{memberId}/dependents")
    @PreAuthorize("hasAnyAuthority('ADD_DEPENDENT','MEMBER', 'VENDOR', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    @Audit(resource = "Member Registration", action = "Add Dependent", actionType = ActionType.CREATE)
    public MemberResponse addDependent(@PathVariable Long memberId,
                                       @RequestBody CreateDependentRequest request) {
        request.setMemberId(memberId);
        return memberService.addDependent(request);
    }

    @PostMapping("/{dependentId}/dependents/upgrade")
    @PreAuthorize("hasAnyAuthority('UPGRADE_MEMBER','MEMBER', 'VENDOR', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    @Audit(resource = "Member Registration", action = "Upgrade To Individual Member", actionType = ActionType.UPDATE)
    public MemberResponse upgradeToIndividualMember(@PathVariable Long dependentId,
                                                    @RequestBody DependentUpgradeRequest request) {
        request.setMemberId(dependentId);
        return memberService.upgradeToIndividualMember(request);
    }

    @PutMapping("/{memberId}/images")
    @Audit(resource = "Member Registration", action = "Add Images", actionType = ActionType.UPDATE)
    private GenericResponse addImages(@PathVariable Long memberId,
                                      @RequestBody CreateMemberImagesRequest request) {
        request.setMemberId(memberId);
        return memberService.addImages(request);
    }

    @PutMapping("/{memberId}/images/upload")
    @Audit(resource = "Member Registration", action = "Upload Images", actionType = ActionType.UPDATE)
    public GenericResponse uploadImage(@PathVariable Long memberId,
                                       @RequestBody UploadMemberImagesRequest request) {
        request.setMemberId(memberId);
        return memberService.uploadImage(request);
    }

    @GetMapping("/{memberId}")
    public MemberResponse getMemberById(@PathVariable long memberId) {
        return memberMapper.toResponse(memberService.findById(memberId));
    }

    @PutMapping("/{memberId}/update-status")
    @PreAuthorize("hasAnyAuthority('CHANGE_MEMBER_STATUS','MEMBER', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    @Audit(resource = "Member Registration", action = "Change Member Status", actionType = ActionType.CREATE)
    public MemberResponse changeMemberStatus(@PathVariable long memberId,
                                             @RequestBody UpdateStatusRequest request) {
        request.setMemberId(memberId);
        return memberService.updateMemberStatus(request);
    }

    @PutMapping("/{memberId}")
    @PreAuthorize("hasAnyAuthority('UPDATE_MEMBER','MEMBER', 'VENDOR', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    @Audit(resource = "Member Registration", action = "Update Member", actionType = ActionType.UPDATE)
    public MemberResponse updateMember(@PathVariable long memberId,
                                       @RequestBody CreateMemberRequest request) {
        request.setId(memberId);
        return memberService.updateMember(request);
    }

    @PutMapping("/dependents/{dependentId}")
    @PreAuthorize("hasAnyAuthority('UPDATE_MEMBER','MEMBER', 'VENDOR', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    @Audit(resource = "Member Registration", action = "Update Member", actionType = ActionType.UPDATE)
    public MemberResponse updateDependent(@PathVariable long dependentId,
                                          @RequestBody CreateDependentRequest request) {
        request.setMemberId(dependentId);
        return memberService.updateDependent(request);
    }

    @GetMapping("/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('READ_MEMBER', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    public Page<MemberResponse> getPaginatedMembers(@PathVariable int page,
                                                    @PathVariable int size,
                                                    @RequestParam(required = false) String searchQuery) {
        return memberService.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,
                "createdDate")), searchQuery);
    }

    @GetMapping("/plan/{planId}/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('READ_MEMBER', 'SUPER_ADMIN', 'ADMIN')")
    public Page<MemberResponse> getAllMembersByPlan(@PathVariable long planId,
                                                    @PathVariable int page,
                                                    @PathVariable int size,
                                                    @RequestParam(required = false) String searchQuery) {
        return memberService.findAllMembersByPlanId(PageRequest.of(page, size), planId, searchQuery);
    }

    @GetMapping("/{memberId}/waiting-period")
    public List<MemberWaitingPeriodResponse> getBenefitsWaitingPeriods(@PathVariable Long memberId) {
        return memberService.findBenefitsWaitingPeriods(memberId);
    }

    @GetMapping("/profile")
    @PreAuthorize("hasAnyAuthority('MEMBER', 'VENDOR')")
    public MemberResponse getMemberProfile() {
        return memberService.findMemberProfile();
    }

    @GetMapping("/search")
    @Audit(resource = "Member Registration", action = "Search Member", actionType = ActionType.READ)
    public List<MemberProfileResponse> searchMember(@RequestParam String searchValue) {
        return memberService.searchMember(searchValue);
    }

    @GetMapping("/service-provider/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('SERVICE_PROVIDER')")
    public ResponseEntity<Page<MemberResponse>> getMembersByServiceProvider(
            @PathVariable int page, @PathVariable int size, @RequestParam(required = false) String memberNumber) {
        return ResponseEntity.ok(memberService.findMembersByServiceProvider(PageRequest.of(page, size), memberNumber));
    }

    @GetMapping("/agents/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('AGENT')")
    public ResponseEntity<Page<MemberResponse>> getMembersByAgent(
            @PathVariable int page, @PathVariable int size, @RequestParam(required = false) String memberNumber) {
        return ResponseEntity.ok(memberService.findMembersByAgent(PageRequest.of(page, size), memberNumber));
    }

    @GetMapping("/{memberId}/dependents/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('READ_MEMBER', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER', 'AGENT')")
    public Page<MemberResponse> getAllDependentsByMemberId(@PathVariable int page, @PathVariable int size,
                                                           @PathVariable Long memberId) {
        return memberService.findAllDependentsByMemberId(PageRequest.of(page, size), memberId);
    }

    @GetMapping("/profile/dependents/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('MEMBER', 'VENDOR')")
    public Page<MemberResponse> getAllDependentsByMemberProfile(@PathVariable int page, @PathVariable int size) {
        return memberService.findAllDependentsByMemberProfile(PageRequest.of(page, size));
    }

}
