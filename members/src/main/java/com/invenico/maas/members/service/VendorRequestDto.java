package com.invenico.maas.members.service;

import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.PlaceOfTradeType;
import com.invenico.maas.members.enums.SpecialQuota;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VendorRequestDto {

    @NotBlank(message = "title is required")
    private String title;

    @NotBlank(message = "first name should be provided")
    private String firstName;

    @NotBlank(message = "last name should be provided")
    private String lastName;

    private String middleName;

    @NotNull(message = "gender is required")
    private Gender gender;

    @NotBlank(message = "National registration number is required")
    private String nationalRegNo;

    @NotBlank(message = "mobile number should be provided")
    private String mobileNumber;

    @NotNull(message = "address is required")
    private String address;

    private String email;

    @NotBlank(message = "Place of trade is required")
    private String placeOfTrade;

    @NotNull(message = "place type is required")
    private PlaceOfTradeType placeOfTradeType;

    private String typeOfTrade;

    @NotNull(message = "Special quota is required")
    private SpecialQuota specialQuota;

    @NotBlank(message = "username should be provided")
    private String username;

    @NotBlank(message = "password should be provided")
    private String password;

}