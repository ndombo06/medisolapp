package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.ApproveVendorRequest;
import com.invenico.maas.members.dto.response.VendorResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VendorService {
    VendorResponse registerVendor(VendorRequestDto request);
    VendorResponse makePayment(String vendorId);
    VendorResponse approveVendor(ApproveVendorRequest request);
    VendorResponse getVendorById(String id);
    Page<VendorResponse> getAllVendors(Pageable pageable, String search);
    VendorResponse getVendorProfile();
}
