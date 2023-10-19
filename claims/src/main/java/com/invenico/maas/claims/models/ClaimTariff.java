package com.invenico.maas.claims.models;

import com.invenico.maas.members.dto.request.CreateClaimTariffRequest;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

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

    public static ClaimTariff fromRequest(CreateClaimTariffRequest request) {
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
