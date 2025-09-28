package com.invenico.maas.billing.enums;

public enum InvoiceStatus {
    UNPAID,
    PAID,
    PARTIALLY_PAID,
    CANCELLED,
    PAYMENT_FAILED;

    public static InvoiceStatus getInvoiceStatus(final PaymentStatus paymentStatus) {
        return switch (paymentStatus) {
            case PAID, SUCCESS, COMPLETED -> InvoiceStatus.PAID;
            case PENDING_REVERSAL, PROCESSING, PENDING, AWAITING_PAYMENT -> UNPAID;
            case REVERSED, CANCELLED, FAILED, EXPIRED -> PAYMENT_FAILED;
        };
    }
}
