package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.enums.PlanType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VerifyBiometricResponse {
    private String authId;
    private int availableVisits;
    private long usedVisits;
    private int totalPlanVisits;
    private PlanType planName;

}
