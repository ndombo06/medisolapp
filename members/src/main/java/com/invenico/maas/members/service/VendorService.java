package com.invenico.maas.members.service;

import com.invenico.maas.members.model.Vendor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VendorService {
    Vendor registerVendor(VendorRequestDto request);
    Vendor makePayment(String vendorId);
    Vendor approveVendor(String vendorId);
    Vendor getVendorById(String id);
    Page<Vendor> getAllVendors(Pageable pageable, String search);
    Vendor getVendorProfile();
}
