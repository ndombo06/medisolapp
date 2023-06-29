package com.invenico.maas.usermanager.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SystemPermissions {

    CREATE_USER("User", "Create"),
    UPDATE_USER("User", "Update"),
    DELETE_USER("User", "Update"),
    ENABLE_USER("User", "Enable"),
    ASSIGN_GROUP_PERMISSION("Permission", "Update"),
    UNASSIGN_GROUP_PERMISSION("Permission", "Update");

    @Getter
    private final String resource;

    @Getter
    private final String description;

}
