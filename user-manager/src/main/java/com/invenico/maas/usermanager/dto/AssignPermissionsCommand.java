package com.invenico.maas.usermanager.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.List;

@Data
public class AssignPermissionsCommand {
    @JsonIgnore
    private long userId;
    private List<String> permissions;
}
