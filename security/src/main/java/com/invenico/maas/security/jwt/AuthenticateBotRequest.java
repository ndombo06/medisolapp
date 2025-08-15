package com.invenico.maas.security.jwt;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthenticateBotRequest {

    @NotBlank(message = "Mobile number is required")
    private String mobileNumber;

}
