package com.invenico.maas.usermanager.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import lombok.Data;

@Data
public class AssignPermissionsCommand {
    @JsonIgnore
    private long userId;
    private List<String> permissions;
}
