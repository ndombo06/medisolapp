package com.invenico.maas.billing.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.invenico.maas.billing.enums.PayoutStatus;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Agent;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(
        name = "payout_transaction",
        indexes = {
                @Index(name = "idx_payout_transaction_id", columnList = "id desc"),
                @Index(name = "idx_payout_transaction_created_date", columnList = "createdDate desc"),
                @Index(name = "idx_payout_transaction_date_time", columnList = "dateTime desc"),
                @Index(name = "idx_payout_transaction_agent_id", columnList = "agent_id"),
                @Index(name = "idx_payout_transaction_status", columnList = "status"),
                @Index(name = "idx_payout_transaction_currency_code", columnList = "currencyCode")
        }
)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayoutTransaction extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDateTime dateTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @Column(precision = 10, scale = 2)
    private BigDecimal paymentAmount;

    @Column(precision = 10, scale = 2)
    private BigDecimal commissionAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Currency currencyCode;

    private String completedBy;

    private String initiatedBy;

    @Enumerated(EnumType.STRING)
    private PayoutStatus status;

    private String transactionReference;

    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dateMoneySettled;

    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDateTime completedDate;
}
