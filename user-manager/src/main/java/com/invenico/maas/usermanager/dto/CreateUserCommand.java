package com.invenico.maas.usermanager.dto;

import com.invenico.maas.usermanager.model.Group;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserCommand {

    @NotEmpty(message = "Name should be provided")
    private String firstName;

    private String lastName;

    private String username;

    @NotBlank(message = "Email should be provided")
    @Email(message = "A valid email should be provided")
    private String email;

    private Group group;

    private String password;

    private String confirmPassword;
}
