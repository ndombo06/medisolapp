package com.invenico.maas.usermanager.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class UpdatePasswordCommand {
    @JsonIgnore
    @NotBlank(message = "Username should be provided")
    private String username;

    @NotBlank(message = "Old password should be provided")
    private String oldPassword;

    @NotBlank(message = "New Password should be provided")
    private String password;

    @NotBlank(message = "Confirm new Password should be provided")
    private String confirmPassword;
}
