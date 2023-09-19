package com.invenico.maas.members.model;

import com.invenico.maas.members.enums.ContributionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import java.time.YearMonth;

@Data
@Embeddable
public class Allocation {

    @Column(name = "contribution_id")
    private YearMonth contributionId;

    @Column(name = "contribution_status")
    @Enumerated(EnumType.STRING)
    private ContributionStatus contributionStatus;
}
