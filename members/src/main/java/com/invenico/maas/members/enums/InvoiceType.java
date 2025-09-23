package com.invenico.maas.members.enums;

import lombok.Getter;

@Getter
public enum InvoiceType {
    SME_SUBSCRIPTION("SME SUBSCRIPTION"),
    MEMBER_PRIMARY("PRIMARY MEMBER SUBSCRIPTION"),
    MEMBER_DEPENDENT("DEPENDENT SUBSCRIPTION"),
    CASH_FUNERAL_COVER("CASH FUNERAL COVER");

    private final String description;

    InvoiceType(String desc) {
        this.description = desc;
    }

    public static PaymentType resolvePaymentType(InvoiceType invoiceType) {
        return switch (invoiceType) {
            case MEMBER_PRIMARY, MEMBER_DEPENDENT -> PaymentType.MEMBER_SUBSCRIPTION;
            case SME_SUBSCRIPTION -> PaymentType.SME_SUBSCRIPTION;
            case CASH_FUNERAL_COVER -> PaymentType.FUNERAL_COVER_PREMIUM;
        };
    }
}