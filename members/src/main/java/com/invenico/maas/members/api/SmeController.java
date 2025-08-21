package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.members.dto.request.ApproveSmeRequest;
import com.invenico.maas.members.dto.request.UpgradeMemberToSmeRequest;
import com.invenico.maas.members.dto.response.SmeResponse;
import com.invenico.maas.members.dto.request.SmeRequestDto;
import com.invenico.maas.members.service.SmeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/vendors")
@RequiredArgsConstructor
public class SmeController {

    private final SmeService smeService;

    @PostMapping("/register")
    @Audit(resource = "SMEs", action = "Register SME", actionType = ActionType.CREATE)
    public ResponseEntity<SmeResponse> register(@RequestBody @Valid SmeRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(smeService.registerSme(dto));
    }

    @PostMapping("/{smeId}/approve")
    @PreAuthorize("hasAnyAuthority('APPROVE_SME', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "SMEs", action = "Approve SME", actionType = ActionType.UPDATE)
    public ResponseEntity<SmeResponse> approve(@PathVariable String smeId,
                                               @RequestBody ApproveSmeRequest approveSmeRequest) {
        approveSmeRequest.setSmeId(smeId);
        return ResponseEntity.ok(smeService.approveSme(approveSmeRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SmeResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(smeService.getSmeById(id));
    }

    @GetMapping("/{page}/{size}")
    public ResponseEntity<Page<SmeResponse>> getAll(@PathVariable int page, @PathVariable int size,
                                                    @RequestParam(required = false) String search) {
        return ResponseEntity.ok(smeService.getAllSmes(PageRequest.of(page, size), search));
    }

    @PostMapping("/member-upgrade")
    @PreAuthorize("hasAnyAuthority('UPGRADE_MEMBER', 'SUPER_ADMIN', 'ADMIN', 'MEMBER', 'AGENT', 'SERVICE_PROVIDER')")
    @Audit(resource = "SMEs", action = "Upgrade Member To SME", actionType = ActionType.UPDATE)
    public SmeResponse upgradeToSme(@RequestBody UpgradeMemberToSmeRequest request) {
        return smeService.upgradeToSme(request);
    }

}