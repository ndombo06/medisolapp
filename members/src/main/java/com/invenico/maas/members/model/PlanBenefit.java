package com.invenico.maas.members.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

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
