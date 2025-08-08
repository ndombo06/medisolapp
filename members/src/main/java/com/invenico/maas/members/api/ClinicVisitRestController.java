package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.members.dto.request.ClinicVisitRequest;
import com.invenico.maas.members.dto.response.ClinicVisitResponse;
import com.invenico.maas.members.service.ClinicVisitService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/visits")
@RequiredArgsConstructor
public class ClinicVisitRestController {

    private final ClinicVisitService clinicVisitService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('UPDATE_VISIT', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER')")
    @Audit(resource = "Member Visits", action = "Create Member Visit", actionType = ActionType.CREATE)
    public ResponseEntity<ClinicVisitResponse> createVisit(@RequestBody ClinicVisitRequest request) {
        return new ResponseEntity<>(clinicVisitService.createVisit(request), HttpStatus.CREATED);
    }

    @GetMapping("/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('READ_VISITS', 'SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<Page<ClinicVisitResponse>> getAllVisits(
            @RequestParam(required = false) String memberNumber,
            @PathVariable int page, @PathVariable int size) {
        return ResponseEntity.ok(clinicVisitService.findAllVisits(memberNumber, PageRequest.of(page, size)));
    }

    @GetMapping("/{clinicVisitId}")
    public ResponseEntity<ClinicVisitResponse> getVisitById(@PathVariable String clinicVisitId) {
        return ResponseEntity.ok(clinicVisitService.findVisitById(clinicVisitId));
    }

    @GetMapping("/member-profile/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('MEMBER', 'VENDOR')")
    public ResponseEntity<Page<ClinicVisitResponse>> getMemberProfileVisits(
            @PathVariable int page, @PathVariable int size) {
        return ResponseEntity.ok(clinicVisitService.findMemberProfileVisits(page, size));
    }

    @GetMapping("/service-provider/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('SERVICE_PROVIDER')")
    public ResponseEntity<Page<ClinicVisitResponse>> getServiceProviderProfileVisits(
            @PathVariable int page, @PathVariable int size, @RequestParam(required = false) String memberNumber) {
        return ResponseEntity.ok(clinicVisitService.findServiceProviderProfileVisits(page, size, memberNumber));
    }
}