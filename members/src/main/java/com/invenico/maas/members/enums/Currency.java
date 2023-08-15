package com.invenico.maas.members.enums;

import lombok.Getter;

@Getter
public enum Currency {

    ZWL("932"),
    USD("840");

    private final String code;

    Currency(final String code) {
        this.code = code;
    }
}
