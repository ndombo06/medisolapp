package com.invenico.maas.billing.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Member;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Getter
@Setter
@ToString
@Entity
@Table(name = "invoice")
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

    private BigDecimal subTotal;

    private BigDecimal taxAmount;

    private BigDecimal taxRate;

    @Column(nullable = false)
    private BigDecimal total;

    private String periodBilled;

    @Transient
    private List<InvoiceItem> items;

    private String invoiceNumber;

    private String billedTo;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dueDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate invoicingDate;

    private String email;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Currency currency;

    public List<InvoiceItem> getItems() {
        if (items == null) {
            items = new ArrayList<>();
        }
        return items;
    }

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

