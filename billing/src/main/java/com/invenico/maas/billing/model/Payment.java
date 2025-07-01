package com.invenico.maas.billing.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.billing.enums.PaymentMethod;
import com.invenico.maas.billing.enums.PaymentStatus;
import com.invenico.maas.billing.enums.PaymentType;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Member;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "payment")
public class Payment extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "invoice_id", referencedColumnName = "id")
    @EqualsAndHashCode.Exclude
    private Invoice invoice;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "member_id", referencedColumnName = "id")
    @EqualsAndHashCode.Exclude
    private Member member;

    private BigDecimal amount;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate paymentDate;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private Currency currency;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    private String gatewayTransactionReference;

    private String gatewayTransactionStatus;

    private String gatewayResponseMessage;

    private String gatewayResponseCode;

    private String transactionReference;

    @Lob
    private String paymentUrl;

    private String vendorName;

    private String vendorId;

    private Long serviceProviderId;

    @Enumerated(EnumType.STRING)
    private PaymentType paymentType;

}
