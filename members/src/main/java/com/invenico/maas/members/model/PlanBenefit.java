package com.invenico.maas.members.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "plan_benefit")
public class PlanBenefit {

    @EmbeddedId
    private PlanBenefitId id;

    private BigDecimal benefitLimit = BigDecimal.ZERO;

    private boolean useGlobalLimit;

}
