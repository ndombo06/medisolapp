package com.invenico.maas.billing.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.billing.enums.PaymentMethod;
import com.invenico.maas.billing.enums.PaymentStatus;
import com.invenico.maas.billing.enums.PaymentType;
import com.invenico.maas.billing.enums.SettlementStatus;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Agent;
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
@Table(name = "payment", indexes = {
        @Index(name = "idx_payment_id", columnList = "id"),
        @Index(name = "idx_payment_created_date", columnList = "createdDate"),
        @Index(name = "idx_payment_invoice_id", columnList = "invoice_id"),
        @Index(name = "idx_payment_member_id", columnList = "member_id"),
        @Index(name = "idx_payment_service_provider_id", columnList = "serviceProviderId"),
        @Index(name = "idx_payment_transaction_reference", columnList = "transactionReference"),
        @Index(name = "idx_payment_payment_status", columnList = "paymentStatus"),
        @Index(name = "idx_payment_agent_id", columnList = "agent_id"),
        @Index(name = "idx_payment_payout_id", columnList = "payoutId"),
        @Index(name = "idx_payment_settlement_status", columnList = "settlementStatus"),
})
public class Payment extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", referencedColumnName = "id")
    @EqualsAndHashCode.Exclude
    private Invoice invoice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", referencedColumnName = "id")
    @EqualsAndHashCode.Exclude
    private Member member;

    private BigDecimal amount;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @Enumerated(EnumType.STRING)
    private SettlementStatus settlementStatus;

    private Long payoutId;
}
