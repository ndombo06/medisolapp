package com.invenico.maas.members.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class WaitingPeriod {

    @Column(name = "waiting_period_months")
    private int waitingPeriodMonths;

    @Column(name = "mandatory_waiting_period")
    private boolean mandatoryWaitingPeriod;

}
