package com.invenico.maas.members.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VendorRequestDto {

    @NotBlank(message = "first name should be provided")
    private String firstName;

    @NotBlank(message = "last name should be provided")
    private String lastName;

    @NotBlank(message = "username should be provided")
    private String username;

    @NotBlank(message = "password should be provided")
    private String password;

    private String email;

    @NotNull(message = "Location should be provided")
    private Long serviceProviderId;

    @NotBlank(message = "mobile number should be provided")
    private String mobileNumber;
}