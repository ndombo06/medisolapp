package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.Hibernate;

import java.util.Objects;


@Getter
@Setter
@ToString
@Entity
@Table(name = "benefit", indexes = {
        @Index(name = "idx_benefit_id", columnList = "id"),
})
public class Benefit extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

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
