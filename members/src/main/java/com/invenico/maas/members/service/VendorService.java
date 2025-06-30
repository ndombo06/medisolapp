package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.ApproveVendorRequest;
import com.invenico.maas.members.dto.response.VendorResponse;
import com.invenico.maas.members.enums.VendorStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VendorService {
    VendorResponse registerVendor(VendorRequestDto request);
    VendorResponse makePayment(String vendorId);
    VendorResponse approveVendor(ApproveVendorRequest request);
    VendorResponse getVendorById(String id);
    Page<VendorResponse> getAllVendors(Pageable pageable, String search);
    VendorResponse getVendorProfile();

    void updateVendorStatus(String id, VendorStatus vendorStatus);
}
