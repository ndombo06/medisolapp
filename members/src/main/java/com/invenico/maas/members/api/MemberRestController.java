package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.*;
import com.invenico.maas.members.dto.response.MemberProfileResponse;
import com.invenico.maas.members.dto.response.MemberResponse;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.mappers.MemberMapper;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.usermanager.permissions.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/members")
public class MemberRestController {

    private final MemberService memberService;
    private final MemberMapper memberMapper;

    @PostMapping("/create")
    @CanCreateMember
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
    @CanRegisterAgentMember
    @Audit(resource = "Member Registration", action = "Register Member", actionType = ActionType.CREATE)
    public MemberResponse registerAgentMember(@RequestBody RegisterMemberRequest request) {
        return memberService.registerAgentMember(request);
    }

    @PostMapping("/{memberId}/dependents")
    @CanAddDependent
    @Audit(resource = "Member Registration", action = "Add Dependent", actionType = ActionType.CREATE)
    public MemberResponse addDependent(@PathVariable Long memberId,
                                       @RequestBody CreateDependentRequest request) {
        request.setMemberId(memberId);
        return memberService.addDependent(request);
    }

    @PostMapping("/{dependentId}/dependents/upgrade")
    @CanUpgradeMember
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

    @GetMapping
    public MemberResponse getMemberByMemberNumber(@RequestParam String memberNumber) {
        return memberMapper.toResponse(memberService.findMemberByMemberNumber(memberNumber));
    }

    @PutMapping("/{memberId}/update-status")
    @CanChangeMemberStatus
    @Audit(resource = "Member Registration", action = "Change Member Status", actionType = ActionType.CREATE)
    public MemberResponse changeMemberStatus(@PathVariable long memberId,
                                             @RequestBody UpdateStatusRequest request) {
        request.setMemberId(memberId);
        return memberService.updateMemberStatus(request);
    }

    @PutMapping("/{memberId}")
    @CanUpdateMember
    @Audit(resource = "Member Registration", action = "Update Member", actionType = ActionType.UPDATE)
    public MemberResponse updateMember(@PathVariable long memberId,
                                       @RequestBody CreateMemberRequest request) {
        request.setId(memberId);
        return memberService.updateMember(request);
    }

    @PutMapping("/dependents/{dependentId}")
    @CanAddDependent
    @Audit(resource = "Member Registration", action = "Update Member", actionType = ActionType.UPDATE)
    public MemberResponse updateDependent(@PathVariable long dependentId,
                                          @RequestBody CreateDependentRequest request) {
        request.setMemberId(dependentId);
        return memberService.updateDependent(request);
    }

    @GetMapping("/{page}/{size}")
    @CanReadMember
    public Page<MemberResponse> getPaginatedMembers(@PathVariable int page,
                                                    @PathVariable int size) {
        return memberService.findAll(PageRequest.of(page, size));
    }

    @GetMapping("/plan/{planId}/{page}/{size}")
    @CanReadMember
    public Page<MemberResponse> getAllMembersByPlan(@PathVariable long planId,
                                                    @PathVariable int page,
                                                    @PathVariable int size,
                                                    @RequestParam(required = false) String searchQuery) {
        return memberService.findAllMembersByPlanId(PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdDate")), planId, searchQuery);
    }

    @GetMapping("/profile")
    @CanReadMemberProfile
    public MemberResponse getMemberProfile() {
        return memberService.findMemberProfile();
    }

    @GetMapping("/search")
    @Audit(resource = "Member Registration", action = "Search Member", actionType = ActionType.READ)
    public List<MemberProfileResponse> searchMember(@RequestParam String searchValue) {
        return memberService.searchMember(searchValue);
    }

    @GetMapping("/service-provider/{page}/{size}")
    @CanReadServiceProviderMembers
    public ResponseEntity<Page<MemberResponse>> getMembersByServiceProvider(@PathVariable int page,
                                                                            @PathVariable int size) {
        return ResponseEntity.ok(memberService.findMembersByServiceProvider(PageRequest.of(page, size)));
    }

    @GetMapping("/agents/{page}/{size}")
    @CanReadAgentMembers
    public ResponseEntity<Page<MemberResponse>> getMembersByAgent(
            @PathVariable int page, @PathVariable int size, @RequestParam(required = false) String memberNumber) {
        return ResponseEntity.ok(memberService.findMembersByAgent(PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdDate")), memberNumber));
    }

    @GetMapping("/{memberId}/dependents/{page}/{size}")
    @CanReadMember
    public Page<MemberResponse> getAllDependentsByMemberId(@PathVariable int page, @PathVariable int size,
                                                           @PathVariable Long memberId) {
        return memberService.findAllDependentsByMemberId(PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdDate")), memberId);
    }

    @GetMapping("/profile/dependents/{page}/{size}")
    @CanReadMemberProfile
    public Page<MemberResponse> getAllDependentsByMemberProfile(@PathVariable int page, @PathVariable int size) {
        return memberService.findAllDependentsByMemberProfile(PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdDate")));
    }

    @PostMapping("/{memberId}/funeral-cover/accept")
    public MemberResponse acceptCover(@PathVariable Long memberId) {
        return memberService.acceptCover(memberId);
    }

    @GetMapping("/funeral-cover")
    public Page<MemberResponse> getMembersWithFuneralCover(
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate endDate,
            @RequestParam(required = false) MemberStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return memberService.getMembersWithFuneralCoverByDateRange(startDate, endDate, status, page, size);
    }
}
