package com.invenico.maas.usermanager.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.usermanager.model.Group;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateClientUserRequest {

    @NotBlank(message = "Username should be provided")
    private String username;

    @NotBlank(message = "Email should be provided")
    @Email(message = "A valid email should be provided")
    private String email;

    @JsonIgnore
    @NotBlank(message = "Password should be provided")
    private String password;

    @JsonIgnore
    @NotBlank(message = "Confirm password should be provided")
    private String confirmPassword;

    @NotBlank(message = "Name should be provided")
    private String name;

    @JsonIgnore
    private Group group;

    @JsonIgnore
    private boolean passwordGenerated;

    @JsonIgnore
    private Long serviceProviderId;
}
