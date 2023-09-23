package com.invenico.maas.claims.models;

import com.invenico.maas.claims.dto.request.CreateTariffRequest;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@Entity
@Table(name = "claim_tariff")
public class ClaimTariff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tariffNo;

    private String mods;

    private BigDecimal quantity;

    private Integer year;

    private Integer month;

    private String days;

    @Lob
    private String narrative;

    private BigDecimal feesCharged;

    @Embedded
    private ClaimProcessResult result;

    public static ClaimTariff fromRequest(CreateTariffRequest request) {
        ClaimTariff claimTariff = new ClaimTariff();
        claimTariff.setTariffNo(request.getTariffNo());
        claimTariff.setMods(request.getMods());
        claimTariff.setQuantity(request.getQuantity());
        claimTariff.setYear(request.getYear());
        claimTariff.setMonth(request.getMonth());
        claimTariff.setDays(request.getDays());
        claimTariff.setNarrative(request.getNarrative());
        claimTariff.setFeesCharged(request.getFeesCharged());
        return claimTariff;
    }
}
