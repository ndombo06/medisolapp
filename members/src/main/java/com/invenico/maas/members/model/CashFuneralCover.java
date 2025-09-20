package com.invenico.maas.members.model;

import com.invenico.maas.members.enums.MemberStatus;
import jakarta.persistence.Embeddable;
import lombok.Data;

import java.time.LocalDate;

@Data
@Embeddable
public class CashFuneralCover {

    private MemberStatus funeralCoverStatus;

    private LocalDate acceptanceDate;

    private LocalDate waitingPeriodEnd;

}
