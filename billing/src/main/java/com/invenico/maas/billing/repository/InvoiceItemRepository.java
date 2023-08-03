package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.InvoiceItem;
import com.invenico.maas.commons.jpa.BaseRepository;

import java.util.List;

public interface InvoiceItemRepository extends BaseRepository<InvoiceItem> {
    List<InvoiceItem> findAllByInvoice(Invoice invoice);
}
