package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.helpers.NationalId;
import com.invenico.maas.members.model.Address;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateMemberRequest {

    @JsonIgnore
    private Long id;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Surname is required")
    private String surname;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @NationalId
    @NotNull(message = "national ID is required")
    private String idNumber;

    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Mobile number is required")
    private String mobileNumber;

    @PastOrPresent(message = "Invalid date of birth")
    @NotNull(message = "Date of birth is required")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dob;

    @NotNull(message = "Plan is required")
    private Long planId;

    private Address physicalAddress;

    @NotNull(message = "Clinic is required")
    private Long serviceProviderId;

    private String memberImageFileName;

    private String idFrontImageFileName;

    private String idBackImageFileName;
}
