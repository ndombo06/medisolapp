package com.invenico.maas.billing.job;

import com.invenico.maas.billing.events.SendInvoiceEvent;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.repository.InvoiceItemRepository;
import com.invenico.maas.billing.repository.InvoiceRepository;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
public class BillingInvoiceWriter implements ItemWriter<Invoice> {

    private final InvoiceRepository invoiceRepository;

    private final InvoiceItemRepository invoiceItemRepository;

    public BillingInvoiceWriter(InvoiceRepository invoiceRepository,
                                InvoiceItemRepository invoiceItemRepository) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
    }

    @Override
    @Transactional
    public void write(Chunk<? extends Invoice> items) {

        log.info("---> Save invoices with size [{}]", items.getItems().size());
        for (Invoice invoice : items.getItems()) {
            Invoice persistedInvoice = invoiceRepository.save(invoice);
            log.info("---> Persisted Invoice id [{}]", persistedInvoice.getId());
            val invoiceItems = invoice.getItems()
                    .stream()
                    .peek(invoiceItem -> invoiceItem.setInvoice(persistedInvoice))
                    .toList();
            persistedInvoice.setInvoiceNumber(String.format("%07d", persistedInvoice.getId()));
            invoiceRepository.save(persistedInvoice);
            invoiceItemRepository.saveAll(invoiceItems);
        }
    }
}
