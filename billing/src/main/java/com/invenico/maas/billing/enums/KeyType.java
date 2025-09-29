package com.invenico.maas.billing.enums;

import lombok.Getter;

@Getter
public enum KeyType {

    CITY_COUNCIL_MERCHANT("City Council Merchant"),
    ZB_LIFE_MERCHANT("Zb Life Merchant");

    private final  String displayName;
    KeyType(String displayName) {
        this.displayName = displayName;
    }
}
