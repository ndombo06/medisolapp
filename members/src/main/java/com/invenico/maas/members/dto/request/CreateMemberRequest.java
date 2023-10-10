package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MaritalStatus;
import com.invenico.maas.members.model.Address;
import com.invenico.maas.members.model.BankingDetail;
import com.invenico.maas.members.model.NextOfKin;
import com.invenico.maas.members.model.PreviousMembershipScheme;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateMemberRequest {

    @JsonIgnore
    private Long id;

    private String title;

    @NotBlank(message = "First name should be provided")
    private String firstName;

    @NotBlank(message = "Surname should be provided")
    private String surname;

    @NotNull(message = "Gender should be provided")
    private Gender gender;

    @NotNull(message = "Marital status should be provided")
    private MaritalStatus maritalStatus;

    private String idNumber;

    private String passportNumber;

    @Email(message = "Invalid email format")
    @NotNull(message = "Email should be provided")
    private String email;

    @NotBlank(message = "Mobile number should be provided")
    private String mobileNumber;

    private String telephone;

    private BankingDetail bankingDetail;

    @NotNull(message = "Date of birth should be provided")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dob;

    @NotNull(message = "Plan should be provided")
    private Long planId;

    @JsonIgnore
    private Long employerId;

    private Address physicalAddress;

    private Address postalAddress;

    private boolean waitingPeriodEnabled;

    private NextOfKin nextOfKin;

    private Set<PreviousMembershipScheme> previousMembershipSchemes;

    private boolean preExistingCondition;

}
