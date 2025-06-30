package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.PlanBenefit;
import lombok.Data;

@Data
public class PlanBenefitResponse {

    private Benefit benefit;

    private Long planId;

    public static PlanBenefitResponse fromEntity(final PlanBenefit planBenefit) {
        final PlanBenefitResponse planBenefitResponse = new PlanBenefitResponse();
        planBenefitResponse.setBenefit(planBenefit.getId().getBenefit());
        planBenefitResponse.setPlanId(planBenefit.getId().getPlan().getId());
        return planBenefitResponse;
    }
}
