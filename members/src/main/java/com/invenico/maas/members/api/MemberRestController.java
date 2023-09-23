package com.invenico.maas.members.api;

import com.invenico.maas.members.dto.request.CreateIndividualMemberRequest;
import com.invenico.maas.members.dto.request.CreateMemberRequest;
import com.invenico.maas.members.dto.request.UpdateStatusRequest;
import com.invenico.maas.members.dto.response.MemberWaitingPeriodResponse;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.service.MemberService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/members")
public class MemberRestController {

    private final MemberService memberService;

    public MemberRestController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/corporate/{employerId}")
    public Member createCorporateMember(@PathVariable long employerId,
                                        @RequestBody CreateMemberRequest request) {
        request.setEmployerId(employerId);
        return memberService.createCorporateMember(request);
    }

    @PostMapping("/individual")
    public Member createIndividualMember(@RequestBody CreateIndividualMemberRequest request) {
        return memberService.createIndividualMember(request);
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

    @GetMapping("/employer/{employerId}/{page}/{size}")
    public Page<Member> getAllMembersByEmployer(@PathVariable long employerId,
                                                @PathVariable int page,
                                                @PathVariable int size,
                                                @RequestParam(required = false) String searchQuery) {
        return memberService.findAllMembersByEmployerId(PageRequest.of(page, size), employerId, searchQuery);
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

}
