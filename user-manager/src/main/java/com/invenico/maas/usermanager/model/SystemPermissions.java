package com.invenico.maas.usermanager.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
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

    CREATE_AGENT("Agent", "Agent", "Create"),
    UPDATE_AGENT("Agent", "Agent", "Update"),
    DELETE_AGENT("Agent", "Agent", "Delete"),
    READ_AGENT("Agent", "Agent", "Read"),

    CREATE_BENEFIT("Benefit", "Benefit", "Create"),
    UPDATE_BENEFIT("Benefit", "Benefit", "Update"),
    DELETE_BENEFIT("Benefit", "Benefit", "Delete"),
    CREATE_MEMBER("Member", "Member", "Create"),
    ADD_DEPENDENT("Dependent", "Dependent", "Add"),
    UPGRADE_MEMBER("Member", "Member", "Upgrade"),
    CHANGE_MEMBER_STATUS("Member", "Member", "Change"),
    UPDATE_MEMBER("Member", "Member", "Update"),
    READ_MEMBER("Member", "Member", "Read"),
    ENROL_BIOMETRIC("Biometric", "Biometric", "Enroll"),
    VERIFY_BIOMETRIC("Biometric", "Biometric", "Verify"),
    GENERATE_CERTIFICATE("Member", "Certificate", "Generate"),
    TERMINATE_MEMBER("Member", "Member", "Terminate"),
    CREATE_PLAN("Plan", "Plan", "Create"),
    UPDATE_PLAN("Plan", "Plan", "Update"),
    DELETE_PLAN("Plan", "Plan", "Delete"),
    CREATE_CLINIC("Clinic", "Clinic", "Create"),
    UPDATE_CLINIC("Clinic", "Clinic", "Update"),
    DELETE_CLINIC("Clinic", "Clinic", "Delete"),
    READ_PAYMENTS("Payment", "Payment", "Read"),
    UPDATE_PAYMENTS("Payment", "Payment", "Update"),
    READ_INVOICE("Invoice", "Invoice", "Read"),
    APPROVE_VENDOR("Vendor", "Vendor", "Approve"),

    CHANGE_CONFIGS("Config", "Config", "Change");

    private final String resource;

    private final String permissionCategory;

    private final String description;

}
