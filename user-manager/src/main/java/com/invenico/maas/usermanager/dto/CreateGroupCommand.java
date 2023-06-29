package com.invenico.maas.usermanager.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
public class CreateGroupCommand {

    @NotBlank(message = "Name of group should be provided")
    @Size(max = 100, message = "Group name can not be more than 100 characters long")
    private String name;

    @JsonIgnore
    private long id;

    @Size(max = 500, message = "Group description can not be more than 500 characters long")
    private String description;

}
