package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.PlaceOfTradeType;
import com.invenico.maas.members.enums.SpecialQuota;
import com.invenico.maas.members.helpers.NationalId;
import com.invenico.maas.members.model.Address;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SmeRequestDto {

    @PastOrPresent(message = "Invalid date of birth")
    @NotNull(message = "Date of birth is required")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dob;

    @NotBlank(message = "title is required")
    private String title;

    @NotBlank(message = "first name should be provided")
    private String firstName;

    @NotBlank(message = "last name should be provided")
    private String lastName;

    private String middleName;

    @NotNull(message = "gender is required")
    private Gender gender;

    @NationalId
    @NotBlank(message = "National registration number is required")
    private String idNumber;

    @NotBlank(message = "mobile number should be provided")
    private String mobileNumber;

    @NotNull(message = "address is required")
    private Address address;

    private String email;

    @NotBlank(message = "Place of trade is required")
    private String placeOfTrade;

    @NotNull(message = "place type is required")
    private PlaceOfTradeType placeOfTradeType;

    private String typeOfTrade;

    @NotNull(message = "Special quota is required")
    private SpecialQuota specialQuota;

    @NotNull(message = "Plan should be selected")
    private Long planId;

    @NotNull(message = "Clinic is required")
    private Long serviceProviderId;

}