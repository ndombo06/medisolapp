package com.invenico.maas.billing.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.billing.enums.PaymentMethod;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Employer;
import com.invenico.maas.members.model.Individual;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;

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
    @JoinColumn(name = "individual_id", referencedColumnName = "id")
    @EqualsAndHashCode.Exclude
    private Individual individual;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employer_id", referencedColumnName = "id")
    @EqualsAndHashCode.Exclude
    private Employer employer;

    private BigDecimal amount;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate paymentDate;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private Currency currency;

}
