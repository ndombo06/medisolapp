package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.claims.dto.request.CreateTariffRequest;
import com.invenico.maas.members.enums.Relationship;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.Set;
import lombok.Data;

@Data
public class CreateClaimRequest {

    @NotBlank(message = "Membership number should be provided")
    private String membershipNumber;

    @NotBlank(message = "Document number should be provided")
    private String documentNumber;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dateReceived;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dateOfTreatment;

    @NotNull(message = "Service provider should be provided")
    private Long serviceProviderId;

    @Valid
    @NotNull(message = "Tariffs should be provided")
    private Set<CreateTariffRequest> tariffs;

    @NotNull(message = "Relationship to the member should be provided")
    private Relationship relationship;

    private boolean book;


}
