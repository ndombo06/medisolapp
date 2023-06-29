package com.invenico.maas.usermanager.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class UpdateUserCommand {
    @JsonIgnore
    private long id;

    @JsonIgnore
    private String username;

    private String name;

    @NotBlank(message = "Email should be provided")
    @Email(message = "A valid email should be provided")
    private String email;
}
