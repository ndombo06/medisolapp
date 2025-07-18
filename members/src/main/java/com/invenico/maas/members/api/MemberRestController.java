package com.invenico.maas.members.api;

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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/members")
public class MemberRestController {

    private final MemberService memberService;

    private final MemberMapper memberMapper;

    @PostMapping("/create")
    public MemberResponse createMember(@RequestBody CreateMemberRequest request) {
        return memberService.createMember(request);
    }

    @PostMapping("/register")
    public MemberResponse registerMember(@RequestBody CreateMemberRequest request) {
        return memberService.createMember(request);
    }

    @PostMapping("/agent/register")
    public MemberResponse registerAgentMember(@RequestBody RegisterMemberRequest request) {
        return memberService.registerAgentMember(request);
    }

    @PostMapping("/{memberId}/dependents")
    public MemberResponse addDependent(@PathVariable Long memberId,
                                       @RequestBody CreateDependentRequest request) {
        request.setMemberId(memberId);
        return memberService.addDependent(request);
    }

    @PostMapping("/{memberId}/dependents/upgrade")
    public MemberResponse upgradeToIndividualMember(@PathVariable Long memberId,
                                                    @RequestBody DependentUpgradeRequest request) {
        request.setMemberId(memberId);
        return memberService.upgradeToIndividualMember(request);
    }

    @PutMapping("/{memberId}/images")
    private GenericResponse addImages(@PathVariable Long memberId,
                                      @RequestBody CreateMemberImagesRequest request) {
        request.setMemberId(memberId);
        return memberService.addImages(request);
    }

    @PutMapping("/{memberId}/images/upload")
    private GenericResponse uploadImage(@PathVariable Long memberId,
                                        @RequestBody UploadMemberImagesRequest request) {
        request.setMemberId(memberId);
        return memberService.uploadImage(request);
    }

    @GetMapping("/{memberId}")
    public MemberResponse getMemberById(@PathVariable long memberId) {
        return memberMapper.toResponse(memberService.findById(memberId));
    }

    @PutMapping("/{memberId}/update-status")
    public MemberResponse changeMemberStatus(@PathVariable long memberId,
                                             @RequestBody UpdateStatusRequest request) {
        request.setMemberId(memberId);
        return memberService.updateMemberStatus(request);
    }

    @PutMapping("/{memberId}")
    public MemberResponse updateMember(@PathVariable long memberId,
                                       @RequestBody CreateMemberRequest request) {
        request.setId(memberId);
        return memberService.updateMember(request);
    }

    @GetMapping("/{page}/{size}")
    public Page<MemberResponse> getPaginatedMembers(@PathVariable int page,
                                                    @PathVariable int size,
                                                    @RequestParam(required = false) String searchQuery) {
        return memberService.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,
                "createdDate")), searchQuery);
    }

    @GetMapping("/plan/{planId}/{page}/{size}")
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
    public MemberResponse getMemberProfile() {
        return memberService.findMemberProfile();
    }

    @GetMapping("/search")
    public MemberProfileResponse searchMember(@RequestParam String memberNumber) {
        return memberService.searchMember(memberNumber);
    }

    @GetMapping("/service-provider/{page}/{size}")
    public ResponseEntity<Page<MemberResponse>> getMembersByServiceProvider(
            @PathVariable int page, @PathVariable int size, @RequestParam(required = false) String memberNumber) {
        return ResponseEntity.ok(memberService.findMembersByServiceProvider(PageRequest.of(page, size), memberNumber));
    }

    @GetMapping("/agents/{page}/{size}")
    public ResponseEntity<Page<MemberResponse>> getMembersByAgent(
            @PathVariable int page, @PathVariable int size, @RequestParam(required = false) String memberNumber) {
        return ResponseEntity.ok(memberService.findMembersByAgent(PageRequest.of(page, size), memberNumber));
    }

    @GetMapping("/{memberId}/dependents/{page}/{size}")
    public Page<MemberResponse> getAllDependentsByMemberId(@PathVariable int page, @PathVariable int size,
                                                           @PathVariable Long memberId) {
        return memberService.findAllDependentsByMemberId(PageRequest.of(page, size), memberId);
    }

    @GetMapping("/profile/dependents/{page}/{size}")
    public Page<MemberResponse> getAllDependentsByMemberProfile(@PathVariable int page, @PathVariable int size) {
        return memberService.findAllDependentsByMemberProfile(PageRequest.of(page, size));
    }

}
