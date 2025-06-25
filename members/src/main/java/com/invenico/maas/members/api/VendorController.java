package com.invenico.maas.members.api;

import com.invenico.maas.members.dto.request.ApproveVendorRequest;
import com.invenico.maas.members.dto.response.VendorResponse;
import com.invenico.maas.members.service.VendorRequestDto;
import com.invenico.maas.members.service.VendorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final VendorService vendorService;

    @PostMapping("/register")
    public ResponseEntity<VendorResponse> register(@RequestBody @Valid VendorRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vendorService.registerVendor(dto));
    }

   // @PostMapping("/{id}/payment")
    public ResponseEntity<VendorResponse> makePayment(@PathVariable String id) {
        return ResponseEntity.ok(vendorService.makePayment(id));
    }

    @PostMapping("/{vendorId}/approve")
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

    @GetMapping("/profile")
    public ResponseEntity<VendorResponse> getProfile() {
        return ResponseEntity.ok(vendorService.getVendorProfile());
    }
}