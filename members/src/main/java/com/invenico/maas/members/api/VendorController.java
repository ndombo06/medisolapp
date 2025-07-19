package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.members.dto.request.ApproveVendorRequest;
import com.invenico.maas.members.dto.request.UpgradeMemberToVendorRequest;
import com.invenico.maas.members.dto.response.VendorResponse;
import com.invenico.maas.members.service.VendorRequestDto;
import com.invenico.maas.members.service.VendorService;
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
public class VendorController {

    private final VendorService vendorService;

    @PostMapping("/register")
    @Audit(resource = "SMEs", action = "Register Vendor", actionType = ActionType.CREATE)
    public ResponseEntity<VendorResponse> register(@RequestBody @Valid VendorRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vendorService.registerVendor(dto));
    }

    @PostMapping("/{vendorId}/approve")
    @PreAuthorize("hasAnyAuthority('APPROVE_VENDOR', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "SMEs", action = "Approve Vendor", actionType = ActionType.UPDATE)
    public ResponseEntity<VendorResponse> approve(@PathVariable String vendorId,
                                                  @RequestBody ApproveVendorRequest approveVendorRequest) {
        approveVendorRequest.setVendorId(vendorId);
        return ResponseEntity.ok(vendorService.approveVendor(approveVendorRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VendorResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(vendorService.getVendorById(id));
    }

    @GetMapping("/{page}/{size}")
    public ResponseEntity<Page<VendorResponse>> getAll(@PathVariable int page, @PathVariable int size,
                                                       @RequestParam(required = false) String search) {
        return ResponseEntity.ok(vendorService.getAllVendors(PageRequest.of(page, size), search));
    }

    @PostMapping("/member-upgrade")
    @PreAuthorize("hasAnyAuthority('UPGRADE_MEMBER', 'SUPER_ADMIN', 'ADMIN', 'MEMBER', 'AGENT', 'SERVICE_PROVIDER')")
    @Audit(resource = "SMEs", action = "Upgrade Member To Vendor", actionType = ActionType.UPDATE)
    public VendorResponse upgradeToVendor(@RequestBody UpgradeMemberToVendorRequest request) {
        return vendorService.upgradeToVendor(request);
    }

}