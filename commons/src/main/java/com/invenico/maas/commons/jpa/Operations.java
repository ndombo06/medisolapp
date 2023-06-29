package com.invenico.maas.commons.jpa;

public enum Operations {
    GREATER_THAN(">"),
    LESS_THAN("<"),
    EQUALS(":"),
    NOT_EQUALS("!");

    final String sign;

    Operations(String sign) {
        this.sign = sign;
    }
}
