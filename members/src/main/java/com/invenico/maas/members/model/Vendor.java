package com.invenico.maas.members.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.PlaceOfTradeType;
import com.invenico.maas.members.enums.SpecialQuota;
import com.invenico.maas.members.enums.VendorStatus;
import com.invenico.maas.usermanager.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "vendor")
public class Vendor extends AbstractAuditingEntity {

    @Id
    private String id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    private VendorStatus vendorStatus;

    @Embedded
    private SubscriptionDetails subscription;

    private String title;

    private String middleName;

    private Gender gender;

    private String nationalRegNo;

    private String mobileNumber;

    private String address;

    private String placeOfTrade;

    @Enumerated(EnumType.STRING)
    private PlaceOfTradeType placeOfTradeType;

    private String typeOfTrade;

    @Enumerated(EnumType.STRING)
    private SpecialQuota specialQuota;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDateTime approvalDate;

    @Lob
    private String remarks;

}