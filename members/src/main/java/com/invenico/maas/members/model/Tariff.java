package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@Entity
@Table(name = "benefit")
public class Tariff extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tariff_no", nullable = false, unique = true)
    private String tariffNo;

    @Lob
    @Column(name = "description")
    private String description;

    @Column(name = "fees", nullable = false)
    private BigDecimal fees;

    @ManyToOne
    @JoinColumn(name = "benefit_id", foreignKey = @ForeignKey(name = "FK_tariff_benefit"))
    private Benefit benefit;


}
