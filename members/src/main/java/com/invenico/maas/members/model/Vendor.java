package com.invenico.maas.members.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.PlaceOfTradeType;
import com.invenico.maas.members.enums.SpecialQuota;
import com.invenico.maas.members.enums.VendorStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "vendor", indexes = {
        @Index(name = "idx_vendor_id", columnList = "id"),
        @Index(name = "idx_vendor_created_date", columnList = "createdDate"),
        @Index(name = "idx_vendor_member_id", columnList = "member_id"),
        @Index(name = "idx_vendor_vendor_status", columnList = "vendorStatus"),
})
public class Vendor extends AbstractAuditingEntity {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    private VendorStatus vendorStatus;

    @Embedded
    private SubscriptionDetails subscription;

    private String placeOfTrade;

    @Enumerated(EnumType.STRING)
    private PlaceOfTradeType placeOfTradeType;

    private String typeOfTrade;

    @Enumerated(EnumType.STRING)
    private SpecialQuota specialQuota;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDateTime approvalDate;

    @Lob
    private String remarks;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

}