package com.invenico.maas.billing.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.model.Plan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "invoice_item")
public class InvoiceItem extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_number", length = 64, nullable = false)
    private String memberNumber;

    @Column(name = "member_name")
    private String memberName;

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private Plan plan;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "invoice_id", referencedColumnName = "id",
            foreignKey = @ForeignKey(name = "fk_invoice_item_invoice"))
    @EqualsAndHashCode.Exclude
    private Invoice invoice;

    public InvoiceItem() {
    }

    public InvoiceItem(String memberNumber, String memberName, Plan plan, BigDecimal amount) {
        this.memberNumber = memberNumber;
        this.memberName = memberName;
        this.plan = plan;
        this.amount = amount;
    }

    public static InvoiceItem with(String memberNumber, String memberName, Plan plan, BigDecimal amount) {
        return new InvoiceItem(memberNumber, memberName, plan, amount);
    }

}
