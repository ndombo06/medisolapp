package com.invenico.maas.members.model;

import com.invenico.maas.members.enums.MemberStatus;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import java.time.LocalDate;

@Data
@Embeddable
public class CashFuneralCover {

    @Enumerated(EnumType.STRING)
    private MemberStatus funeralCoverStatus;

    private LocalDate acceptanceDate;

    private LocalDate waitingPeriodEnd;

}
