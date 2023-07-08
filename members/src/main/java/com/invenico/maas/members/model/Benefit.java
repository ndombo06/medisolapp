package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.Hibernate;

import java.math.BigDecimal;
import java.util.Objects;


@Getter
@Setter
@ToString
@Entity
@Table(name = "benefit")
public class Benefit extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal benefitLimit = BigDecimal.ZERO;

    @Column(name = "pre_auth_required")
    private boolean preAuthRequired = false;

    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Plan plan;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Benefit benefit = (Benefit) o;
        return getId() != null && Objects.equals(getId(), benefit.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
