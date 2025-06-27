package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.model.Address;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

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

    @NotNull(message = "national ID is required")
    private String idNumber;

    @Email(message = "Invalid email format")
    @NotNull(message = "Email is required")
    private String email;

    @NotBlank(message = "Mobile number is required")
    private String mobileNumber;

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

    private List<CreateDependentRequest> dependents;
}
