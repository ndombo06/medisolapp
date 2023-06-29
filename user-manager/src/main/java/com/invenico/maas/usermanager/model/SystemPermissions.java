package com.invenico.maas.usermanager.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SystemPermissions {

    CREATE_USER("User", "User", "Create"),
    UPDATE_USER("User", "User", "Update"),
    DELETE_USER("User", "User", "Update"),
    ENABLE_USER("User", "User", "Enable"),
    ASSIGN_GROUP_PERMISSION("Permission", "Permission", "Update"),
    UNASSIGN_GROUP_PERMISSION("Permission", "Permission", "Update"),

    //Group permissions
    CREATE_GROUP("Group", "Group", "Create"),
    UPDATE_GROUP("Group", "Group", "Update"),
    DELETE_GROUP("Group", "Group", "Delete"),



    ;

    @Getter
    private final String resource;

    @Getter
    private final String permissionCategory;

    @Getter
    private final String description;

}
