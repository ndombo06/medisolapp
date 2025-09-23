package com.invenico.maas.billing.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.members.enums.InvoiceType;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.enums.PlanType;
import com.invenico.maas.members.model.Member;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;


@Getter
@Setter
@ToString
@Entity
@Table(name = "invoice", indexes = {
        @Index(name = "idx_invoice_id", columnList = "id"),
        @Index(name = "idx_invoice_created_date", columnList = "createdDate"),
        @Index(name = "idx_invoice_status", columnList = "status"),
        @Index(name = "idx_invoice_member_id", columnList = "member_id"),
        @Index(name = "idx_invoice_member_number", columnList = "member_number"),
        @Index(name = "idx_invoice_period_billed", columnList = "periodBilled"),
        @Index(name = "idx_invoice_invoice_type", columnList = "invoiceType"),
        @Index(name = "idx_invoice_invoice_number", columnList = "invoiceNumber"),
})
public class Invoice extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "member_id")
    private Member member;

    private BigDecimal taxAmount;

    private BigDecimal taxRate;

    @Column(nullable = false)
    private BigDecimal total;

    private String periodBilled;

    private String invoiceNumber;

    private String billedTo;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dueDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate invoicingDate;

    private String email;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Currency currency;

    @Column(name = "member_number", length = 64, nullable = false)
    private String memberNumber;

    @Column(name = "member_name")
    private String memberName;

    @Enumerated(EnumType.STRING)
    private PlanType planName;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    private InvoiceType invoiceType;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Invoice invoice = (Invoice) o;
        return Objects.equals(id, invoice.id)
                && Objects.equals(status, invoice.status);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id, status);
    }
}

