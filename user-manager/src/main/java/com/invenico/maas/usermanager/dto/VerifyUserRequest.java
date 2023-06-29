package com.invenico.maas.usermanager.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyUserRequest {

    @NotBlank(message = "Token ie required")
    private String token;

}
