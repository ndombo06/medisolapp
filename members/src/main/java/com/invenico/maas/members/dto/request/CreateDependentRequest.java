package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.helpers.NationalId;
import com.invenico.maas.members.model.Address;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateDependentRequest {

    @NationalId
    @NotBlank(message = "national ID is required")
    private String nationalId;

    @NotBlank(message = "surname is required")
    private String surname;

    @NotBlank(message = "first name is required")
    private String firstName;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @PastOrPresent(message = "Invalid date of birth")
    @NotNull(message = "Date of birth should be provided")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dob;

    private Address physicalAddress;

    @NotNull(message = "relationship with household head is required")
    private Relationship relationship;

    private Long planId;

    @JsonIgnore
    @NotNull(message = "Member is required")
    private Long memberId;
}
