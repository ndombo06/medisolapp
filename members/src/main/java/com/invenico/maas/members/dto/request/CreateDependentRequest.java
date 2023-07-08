package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MaritalStatus;
import com.invenico.maas.members.enums.Relationship;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateDependentRequest {

    @JsonIgnore
    private Long id;

    @NotBlank(message = "First name should be provided")
    private String firstName;

    @NotBlank(message = "Last name should be provided")
    private String lastName;

    @NotNull(message = "Gender should be provided")
    private Gender gender;

    @NotNull(message = "Date of birth should be provided")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dateOfBirth;

    private String idNumber;

    @NotNull(message = "Relationship should be provided")
    private Relationship relationship;

    @NotNull(message = "Member should be provided")
    private Long memberId;

    @NotNull(message = "Plan should be provided")
    private Long planId;

    @NotNull(message = "Marital status should be provided")
    private MaritalStatus maritalStatus;

    private boolean waitingPeriodEnabled;
}
