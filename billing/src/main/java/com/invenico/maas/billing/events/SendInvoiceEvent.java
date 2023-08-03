package com.invenico.maas.billing.events;

import com.invenico.maas.billing.model.Invoice;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class SendInvoiceEvent extends ApplicationEvent {

    private final Invoice invoice;

    private final HttpServletRequest servletRequest;

    public SendInvoiceEvent(Object source, Invoice invoice, HttpServletRequest servletRequest) {
        super(source);
        this.invoice = invoice;
        this.servletRequest = servletRequest;
    }
}
