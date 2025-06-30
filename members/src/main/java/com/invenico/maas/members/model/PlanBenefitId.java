package com.invenico.maas.members.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Embeddable
@NoArgsConstructor
public class PlanBenefitId implements Serializable {

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private Plan plan;

    @ManyToOne
    @JoinColumn(name = "benefit_id")
    private Benefit benefit;

    public PlanBenefitId(Plan plan, Benefit benefit) {
        this.plan = plan;
        this.benefit = benefit;
    }
}
