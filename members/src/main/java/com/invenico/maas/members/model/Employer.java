package com.invenico.maas.members.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.Hibernate;


@Getter
@Setter
@ToString
@Entity
@Table(name = "employer")
public class Employer extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;

    @Column(nullable = false)
    private String contactPerson;

    @Column(nullable = false)
    private String telephone;

    @Column(nullable = false)
    private String mobilePhone;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dateOfReceivingForms;

    @DecimalMin("0.00")
    private BigDecimal balance;

    @Embedded
    private Address address;

    @Embedded
    private Allocation allocation;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Employer employer = (Employer) o;
        return getId() != null && Objects.equals(getId(), employer.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
