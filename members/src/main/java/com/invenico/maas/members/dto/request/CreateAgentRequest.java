package com.invenico.maas.members.dto.request;

import com.invenico.maas.members.model.Address;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateAgentRequest {

    @NotBlank(message = "first name should be provided")
    private String firstName;

    @NotBlank(message = "last name should be provided")
    private String lastName;

    @NotBlank(message = "mobile number should be provided")
    private String mobileNumber;

    @NotNull(message = "address is required")
    private Address address;

    private String email;

    private Long serviceProviderId;
}
