package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;
import com.invenico.maas.members.dto.request.ApproveVendorRequest;
import com.invenico.maas.members.dto.response.VendorResponse;
import com.invenico.maas.members.enums.VendorStatus;
import com.invenico.maas.members.mappers.VendorMapper;
import com.invenico.maas.members.model.SubscriptionDetails;
import com.invenico.maas.members.model.Vendor;
import com.invenico.maas.members.repository.VendorRepository;
import com.invenico.maas.members.service.VendorRequestDto;
import com.invenico.maas.members.service.VendorService;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.service.GroupService;
import com.invenico.maas.usermanager.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import static com.invenico.maas.commons.BeanValidator.validate;

@Service
@RequiredArgsConstructor
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepository;
    private final GroupService groupService;
    private final UserService userService;
    private final AuthenticatedUserUtil authenticatedUserUtil;
    private final VendorMapper vendorMapper;

    @Override
    public VendorResponse registerVendor(VendorRequestDto request) {
        validate(request);

        final Group group = groupService.findByName(SystemGroups.VENDOR.name());

        final CreateClientUserRequest createClientUserRequest = getCreateClientUserRequest(request, group);

        val user = userService.createVendorUser(createClientUserRequest);

        final Vendor vendor = vendorMapper.map(request);

        vendor.setUser(user);
        vendor.setId(UUID.randomUUID().toString());
        vendor.setVendorStatus(VendorStatus.PAYMENT_PENDING);

        return vendorMapper.map(vendorRepository.save(vendor));
    }

    private static CreateClientUserRequest getCreateClientUserRequest(VendorRequestDto request, Group group) {
        final CreateClientUserRequest createClientUserRequest = new CreateClientUserRequest();
        createClientUserRequest.setUsername(request.getUsername());
        createClientUserRequest.setPassword(request.getPassword());
        createClientUserRequest.setEmail(request.getEmail());
        createClientUserRequest.setPasswordGenerated(false);
        createClientUserRequest.setConfirmPassword(request.getPassword());
        createClientUserRequest.setGroup(group);
        createClientUserRequest.setName(request.getFirstName());
        createClientUserRequest.setLastName(request.getLastName());
        return createClientUserRequest;
    }

    @Override
    public VendorResponse makePayment(String vendorId) {
        final Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new RecordNotFoundException("Vendor not found"));

        final SubscriptionDetails subscription = new SubscriptionDetails();
        subscription.setStartDate(LocalDate.now());
        subscription.setEndDate(LocalDate.now().plusMonths(1));

        vendor.setSubscription(subscription);
        vendor.setVendorStatus(VendorStatus.PENDING_APPROVAL);

        return vendorMapper.map(vendorRepository.save(vendor));
    }

    @Override
    public VendorResponse approveVendor(ApproveVendorRequest request) {
        validate(request);
        final Vendor vendor = vendorRepository.findById(request.getVendorId())
                .orElseThrow(() -> new RecordNotFoundException("Vendor not found"));

        if (vendor.getVendorStatus() == VendorStatus.ACTIVE) {
            throw new InvalidRequestException("Vendor has already been approved");
        }

        if (vendor.getVendorStatus() == VendorStatus.PAYMENT_PENDING) {
            throw new InvalidRequestException("Payment has not been made yet");
        }

        vendor.setVendorStatus(request.isApproved() ? VendorStatus.ACTIVE : VendorStatus.REJECTED);
        vendor.setRemarks(request.getRemarks());
        vendor.setApprovalDate(LocalDateTime.now());

        return vendorMapper.map(vendorRepository.save(vendor));
    }

    @Override
    public VendorResponse getVendorById(String id) {
        final Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Vendor not found"));
        return vendorMapper.map(vendor);
    }

    @Override
    public Page<VendorResponse> getAllVendors(Pageable pageable, String search) {
        if (Objects.isNull(search)) {
            return this.vendorRepository.findAll(pageable)
                    .map(vendorMapper::map);
        } else {
            Specification<Vendor> spec = (new CustomSpecificationTemplateImplBuilder<Vendor>())
                    .buildSpecification(search);
            return this.vendorRepository.findAll(spec, pageable)
                    .map(vendorMapper::map);
        }
    }

    @Override
    public VendorResponse getVendorProfile() {
        final String username = authenticatedUserUtil.getUsername();
        final Vendor vendor = vendorRepository.findByUserUsername(username)
                .orElseThrow(() -> new RecordNotFoundException("Vendor not found"));
        return vendorMapper.map(vendor);
    }

    @Override
    public void updateVendorStatus(final String id, final VendorStatus vendorStatus) {
        final Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Vendor not found"));
        vendor.setVendorStatus(vendorStatus);
        vendorRepository.save(vendor);
    }
}