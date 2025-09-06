package com.invenico.maas.members.enums;

import lombok.Getter;

@Getter
public enum PlanType {
    SCHEME_A("Primary Curative Services Scheme"),
    SCHEME_B("Maternal Health Services scheme");

    private final String desc;

    PlanType(String desc) {
        this.desc = desc;
    }
}
