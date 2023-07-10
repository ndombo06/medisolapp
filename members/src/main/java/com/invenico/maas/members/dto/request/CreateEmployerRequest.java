package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.members.model.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Data
public class CreateEmployerRequest {

    @NotBlank(message = "Employer name should be provided")
    private String name;

    @NotBlank(message = "Representative should be provided")
    private String contactPerson;

    @NotBlank(message = "Telephone should be provided")
    private String telephone;

    @NotBlank(message = "Mobile phone should be provided")
    private String mobilePhone;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email should be provided")
    private String email;

    @NotNull(message = "Date of receiving forms should be provided")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dateOfReceivingForms;

    @DecimalMin("0.00")
    private BigDecimal balance;

    @NotNull(message = "Address should be provided")
    private Address address;

    @Valid
    @NotNull(message = "members should be provided")
    private Set<CreateMemberRequest> members;
}
