package com.invenico.maas.members.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class WaitingPeriod {

    @Column(name = "waiting_period_months", nullable = false)
    private int waitingPeriodMonths;

    @Column(name = "mandatory_waiting_period", nullable = false)
    private boolean mandatoryWaitingPeriod;

    @Column(name = "general_waiting_period", nullable = false)
    private boolean generalWaitingPeriod;

}
