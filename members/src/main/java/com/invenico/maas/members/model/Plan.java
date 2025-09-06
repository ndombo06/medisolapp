package com.invenico.maas.members.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.enums.PlanType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Setter
@Entity
@Table(
        name = "plan",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"currency", "name"})
        }, indexes = {
        @Index(name = "idx_plan_id", columnList = "id"),
        @Index(name = "idx_plan_currency", columnList = "currency"),
        @Index(name = "idx_plan_name", columnList = "name")
})

public class Plan extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @Enumerated(EnumType.STRING)
    @Column(name = "name", length = 32, nullable = false)
    private PlanType name;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", length = 16, nullable = false)
    private Currency currency;

    private BigDecimal price = BigDecimal.ZERO;

    private int visitLimit;

    @Enumerated(EnumType.STRING)
    private BillingCycle billingCycle;

    @JsonProperty("name")
    public String getPlanName() {
        return name.getDesc();
    }

    @JsonProperty("nameCode")
    public PlanType getNameCode() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Plan plan = (Plan) o;
        return Objects.equals(id, plan.id) &&
                Objects.equals(name, plan.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "Plan{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}
