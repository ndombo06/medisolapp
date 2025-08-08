package com.invenico.maas.billing.events;

import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.commons.reports.JasperReportDTO;
import com.invenico.maas.commons.reports.JasperReportGenerator;
import com.invenico.maas.commons.reports.ReportType;
import com.invenico.maas.notifications.emails.Attachment;
import com.invenico.maas.notifications.emails.EmailNotifierTemplate;
import com.invenico.maas.notifications.emails.EmailService;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SendInvoiceEventListener extends EmailNotifierTemplate implements ApplicationListener<SendInvoiceEvent> {

    private final JasperReportGenerator jasperReportGenerator;

    public SendInvoiceEventListener(JasperReportGenerator jasperReportGenerator,
                                    EmailService emailService) {
        super(emailService);
        this.jasperReportGenerator = jasperReportGenerator;
    }

    @Async
    @Override
    public void onApplicationEvent(SendInvoiceEvent event) {

        final Invoice invoice = event.getInvoice();

        try {
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("invoiceId", invoice.getId());
            parameters.put("logo", jasperReportGenerator.getLogo());
            val jasperReportDTO = JasperReportDTO.builder()
                    .reportName("invoice")
                    .reportType(ReportType.PDF)
                    .parameters(parameters)
                    .build();

            val resourceResponse = jasperReportGenerator.generate(jasperReportDTO);

            val file = Objects.requireNonNull(resourceResponse.getBody()).getFile();

            subject = "New Invoice";
            emailFormatter.addParagraph("Please find attached your invoice");
            attachments.add(new Attachment(invoice.getPeriodBilled() + " invoice.pdf", file));
            name = invoice.getBilledTo();
            recipient.add(invoice.getEmail());

        } catch (IOException e) {
            log.error("failed to send invoice {}", e.getMessage());
        }
    }
}
