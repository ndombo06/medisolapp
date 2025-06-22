package com.invenico.maas.members.api;

import com.invenico.maas.members.model.Vendor;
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
    public ResponseEntity<Vendor> register(@RequestBody @Valid VendorRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vendorService.registerVendor(dto));
    }

    @PostMapping("/{id}/payment")
    public ResponseEntity<Vendor> makePayment(@PathVariable String id) {
        return ResponseEntity.ok(vendorService.makePayment(id));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Vendor> approve(@PathVariable String id) {
        return ResponseEntity.ok(vendorService.approveVendor(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vendor> getById(@PathVariable String id) {
        return ResponseEntity.ok(vendorService.getVendorById(id));
    }

    @GetMapping("/{page}/{size}")
    public ResponseEntity<Page<Vendor>> getAll(@PathVariable int page, @PathVariable int size,
                                               @RequestParam(required = false) String search) {
        return ResponseEntity.ok(vendorService.getAllVendors(PageRequest.of(page, size), search));
    }

    @GetMapping("/profile")
    public ResponseEntity<Vendor> getProfile() {
        return ResponseEntity.ok(vendorService.getVendorProfile());
    }
}