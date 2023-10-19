package com.invenico.maas.claims.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.members.enums.ClaimStatus;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.model.ServiceProvider;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@ToString
@Entity
@Table(name = "claim")
public class Claim extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String membershipNumber;

    private String documentNumber;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dateReceived;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dateOfTreatment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "service_provider_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @ToString.Exclude
    private ServiceProvider serviceProvider;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "claim_id")
    @ToString.Exclude
    private Set<ClaimTariff> claimTariffs;

    private Long memberId;

    private Long dependentId;

    private BigDecimal totalAmountClaimed;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;

}
