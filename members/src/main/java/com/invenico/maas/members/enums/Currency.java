package com.invenico.maas.members.enums;

import lombok.Getter;

@Getter
public enum Currency {

    ZIMBABWE_DOLLAR("ZWL"),
    US_DOLLAR("USD");

    private String code;

    Currency(final String code) {
        this.code = code;
    }
}
