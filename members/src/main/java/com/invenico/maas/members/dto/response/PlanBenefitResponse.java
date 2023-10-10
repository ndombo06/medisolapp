package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.PlanBenefit;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class PlanBenefitResponse {

    private Benefit benefit;

    private BigDecimal benefitLimit;

    private Long planId;

    public static PlanBenefitResponse fromEntity(PlanBenefit planBenefit) {
        PlanBenefitResponse planBenefitResponse = new PlanBenefitResponse();
        planBenefitResponse.setBenefit(planBenefit.getId().getBenefit());
        planBenefitResponse.setBenefitLimit(planBenefit.getBenefitLimit());
        planBenefitResponse.setPlanId(planBenefit.getId().getPlan().getId());
        return planBenefitResponse;
    }
}
