package com.invenico.maas.billing.enums;

public enum InvoiceType {
    SME_SUBSCRIPTION,
    MEMBER_PRIMARY,
    MEMBER_DEPENDENT;

    public static PaymentType resolvePaymentType(InvoiceType invoiceType) {
        return switch (invoiceType) {
            case MEMBER_PRIMARY, MEMBER_DEPENDENT -> PaymentType.MEMBER_SUBSCRIPTION;
            case SME_SUBSCRIPTION -> PaymentType.SME_SUBSCRIPTION;
        };
    }
}