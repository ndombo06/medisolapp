package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;
import com.invenico.maas.members.enums.VendorStatus;
import com.invenico.maas.members.model.ServiceProvider;
import com.invenico.maas.members.model.SubscriptionDetails;
import com.invenico.maas.members.model.Vendor;
import com.invenico.maas.members.repository.VendorRepository;
import com.invenico.maas.members.service.ServiceProviderService;
import com.invenico.maas.members.service.VendorRequestDto;
import com.invenico.maas.members.service.VendorService;
import com.invenico.maas.members.utils.AuthenticatedUserUtil;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.service.GroupService;
import com.invenico.maas.usermanager.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import static com.invenico.maas.commons.BeanValidator.validate;

@Service
@RequiredArgsConstructor
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepository;
    private final ServiceProviderService serviceProviderService;
    private final GroupService groupService;
    private final UserService userService;
    private final AuthenticatedUserUtil authenticatedUserUtil;

    @Override
    public Vendor registerVendor(VendorRequestDto request) {
        validate(request);

        final ServiceProvider provider = serviceProviderService.findById(request.getServiceProviderId());
        final Group group = groupService.findByName(SystemGroups.SERVICE_PROVIDER.name());

        final CreateClientUserRequest createClientUserRequest = getCreateClientUserRequest(request, group);

        val user = userService.createVendorUser(createClientUserRequest);

        final Vendor vendor = new Vendor();
        vendor.setAccountDetails(user);
        vendor.setId(UUID.randomUUID().toString());
        vendor.setVendorStatus(VendorStatus.PAYMENT_PENDING);

        vendor.setServiceProvider(provider);
        return vendorRepository.save(vendor);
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
    public Vendor makePayment(String vendorId) {
        final Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new RecordNotFoundException("Vendor not found"));

        final SubscriptionDetails subscription = new SubscriptionDetails();
        subscription.setStartDate(LocalDate.now());
        subscription.setEndDate(LocalDate.now().plusMonths(1));

        vendor.setSubscription(subscription);
        vendor.setVendorStatus(VendorStatus.PENDING);

        return vendorRepository.save(vendor);
    }

    @Override
    public Vendor approveVendor(String vendorId) {
        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new RecordNotFoundException("Vendor not found"));

        vendor.setVendorStatus(VendorStatus.ACTIVE);
        return vendorRepository.save(vendor);
    }

    @Override
    public Vendor getVendorById(String id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Vendor not found"));
    }

    @Override
    public Page<Vendor> getAllVendors(Pageable pageable, String search) {
        if (Objects.isNull(search)) {
            return this.vendorRepository.findAll(pageable);
        } else {
            Specification<Vendor> spec = (new CustomSpecificationTemplateImplBuilder<Vendor>())
                    .buildSpecification(search);
            return this.vendorRepository.findAll(spec, pageable);
        }
    }

    @Override
    public Vendor getVendorProfile() {
        final String username = authenticatedUserUtil.getUsername();
        return vendorRepository.findByAccountDetailsUsername(username)
                .orElseThrow(() -> new RecordNotFoundException("Vendor not found"));
    }
}