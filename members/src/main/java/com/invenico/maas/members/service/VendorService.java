package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.ApproveVendorRequest;
import com.invenico.maas.members.dto.request.UpgradeMemberToVendorRequest;
import com.invenico.maas.members.dto.response.VendorResponse;
import com.invenico.maas.members.enums.VendorStatus;
import com.invenico.maas.members.model.Vendor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VendorService {
    VendorResponse registerVendor(VendorRequestDto request);
    VendorResponse approveVendor(ApproveVendorRequest request);
    VendorResponse getVendorById(String id);
    Page<VendorResponse> getAllVendors(Pageable pageable, String search);
 
    void updateVendorStatus(String id, VendorStatus vendorStatus);

    VendorResponse upgradeToVendor(UpgradeMemberToVendorRequest request);

    VendorResponse findByMemberId(Long memberId);
}
