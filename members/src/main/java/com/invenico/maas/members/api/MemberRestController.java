package com.invenico.maas.members.api;

import com.invenico.maas.members.dto.request.CreateMemberRequest;
import com.invenico.maas.members.dto.request.UpdateStatusRequest;
import com.invenico.maas.members.dto.response.MemberProfileResponse;
import com.invenico.maas.members.dto.response.MemberWaitingPeriodResponse;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/members")
public class MemberRestController {

    private final MemberService memberService;

    @PostMapping("/create")
    public Member createMember(@RequestBody CreateMemberRequest request) {
        return memberService.createMember(request);
    }

    @PostMapping("/register")
    public Member registerMember(@RequestBody CreateMemberRequest request) {
        return memberService.createMember(request);
    }

    @GetMapping("/{memberId}")
    public Member getMemberById(@PathVariable long memberId) {
        return memberService.findById(memberId);
    }

    @PutMapping("/{memberId}/update-status")
    public Member changeMemberStatus(@PathVariable long memberId,
                                     @RequestBody UpdateStatusRequest request) {
        request.setMemberId(memberId);
        return memberService.updateMemberStatus(request);
    }

    @PutMapping("/{memberId}")
    public Member updateMember(@PathVariable long memberId,
                               @RequestBody CreateMemberRequest request) {
        request.setId(memberId);
        return memberService.updateMember(request);
    }

    @GetMapping("/{page}/{size}")
    public Page<Member> getPaginatedMembers(@PathVariable int page,
                                            @PathVariable int size,
                                            @RequestParam(required = false) String searchQuery) {
        return memberService.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,
                "createdDate")), searchQuery);
    }

    @GetMapping("/plan/{planId}/{page}/{size}")
    public Page<Member> getAllMembersByPlan(@PathVariable long planId,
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
    public MemberProfileResponse getMemberProfile() {
        return memberService.findMemberProfile();
    }

    @GetMapping("/search")
    public MemberProfileResponse searchMember(@RequestParam String memberNumber) {
        return memberService.searchMember(memberNumber);
    }

    @GetMapping("/service-provider/{page}/{size}")
    public ResponseEntity<Page<MemberProfileResponse>> getMembersByServiceProvider(
            @PathVariable int page, @PathVariable int size, @RequestParam(required = false) String memberNumber) {
        return ResponseEntity.ok(memberService.findMembersByServiceProvider(PageRequest.of(page, size), memberNumber));
    }

    @GetMapping("/{memberId}/dependents/{page}/{size}")
    public Page<MemberProfileResponse> getAllDependentsByMemberId(@PathVariable int page, @PathVariable int size,
                                                                  @PathVariable Long memberId) {
        return memberService.findAllDependentsByMemberId(PageRequest.of(page, size), memberId);
    }

    @GetMapping("/profile/{page}/{size}")
    public Page<MemberProfileResponse> getAllDependentsByMemberProfile(@PathVariable int page, @PathVariable int size) {
        return memberService.findAllDependentsByMemberProfile(PageRequest.of(page, size));
    }

}
