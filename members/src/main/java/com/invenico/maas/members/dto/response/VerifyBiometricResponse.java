package com.invenico.maas.members.dto.response;

import lombok.Data;

@Data
public class VerifyBiometricResponse {
    private String authId;
    private int availableVisits;
    private int usedVisits;
    private int totalPlanVisits;

    public VerifyBiometricResponse(String authId, int availableVisits, int usedVisits, int totalPlanVisits) {
        this.authId = authId;
        this.availableVisits = availableVisits;
        this.usedVisits = usedVisits;
        this.totalPlanVisits = totalPlanVisits;
    }
}
