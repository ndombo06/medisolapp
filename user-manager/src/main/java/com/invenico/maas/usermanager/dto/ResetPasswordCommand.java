package com.invenico.maas.usermanager.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class ResetPasswordCommand {
    @NotBlank(message = "Token must be provided")
    private String token;

    @NotBlank(message = "Password must be provided")
    private String password;

    @NotBlank(message = "Confirm password must be provided")
    private String confirmPassword;
}
