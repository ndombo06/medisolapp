package com.invenico.maas.members.model;

import jakarta.persistence.Embeddable;
import lombok.Data;

import java.time.LocalDate;

@Data
@Embeddable
public class SubscriptionDetails {

    private LocalDate startDate;

    private LocalDate endDate;

    private String currentBillingPeriod;

}
