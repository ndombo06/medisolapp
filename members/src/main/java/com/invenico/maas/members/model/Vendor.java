package com.invenico.maas.members.model;

import com.invenico.maas.members.enums.VendorStatus;
import com.invenico.maas.usermanager.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "vendor")
public class Vendor {

    @Id
    private String id;

    @OneToOne(fetch = FetchType.EAGER)
    private User accountDetails;

    @ManyToOne
    @JoinColumn(name = "service_provider_id")
    private ServiceProvider serviceProvider;

    @Enumerated(EnumType.STRING)
    private VendorStatus vendorStatus;

    @Embedded
    private SubscriptionDetails subscription;

}