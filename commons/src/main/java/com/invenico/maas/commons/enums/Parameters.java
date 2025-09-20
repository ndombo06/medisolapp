package com.invenico.maas.commons.enums;

import lombok.Getter;

@Getter
public enum Parameters {
    SME_SUBSCRIPTION_CURRENCY("SME licence subscription fee currency"),
    SME_SUBSCRIPTION_FEE("SME licence fee"),

    MEMBER_REGISTRATION_CURRENCY("Member registration fee currency"),
    MEMBER_REGISTRATION_FEE("Member registration fee"),

    SME_REGISTRATION_CURRENCY("SME Licence fee currency"),
    SME_REGISTRATION_FEE("SME Licence fee"),

    SMS_GATEWAY("Default SMS gateway"),

    AGENT_COMMISSION_PERCENT_RATE("Agent commission percent rate"),
    AGENT_COMMISSION_FIXED_RATE("Agent commission fixed rate"),

    CASH_FUNERAL_COVER_PREMIUM("Cash funeral cover premium"),
    CASH_FUNERAL_COVER_PREMIUM_CURRENCY("Agent commission fixed rate");

    private final String desc;

    Parameters(String desc) {
        this.desc = desc;
    }
}
