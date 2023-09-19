package com.invenico.maas.members.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class PeriodIsPreviousScheme {

    @Column(name = "less_than_90_days_waiting_period")
    private int lessThan90DaysWaitingPeriod;

    @Column(name = "more_than_90_days_waiting_period")
    private int moreThan90DaysWaitingPeriod;
}
