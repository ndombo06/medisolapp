package com.invenico.maas.usermanager.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.Set;

@Getter
public class AssignUserPermissionRequest {

    private Set<Long> authoritiesId;

    @NotNull(message = "Role id should be provided")
    private Long roleId;
}
