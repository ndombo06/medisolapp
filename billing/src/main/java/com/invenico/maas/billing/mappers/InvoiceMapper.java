package com.invenico.maas.billing.mappers;

import com.invenico.maas.billing.dto.response.InvoiceItemResponse;
import com.invenico.maas.billing.dto.response.InvoiceResponse;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.InvoiceItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface InvoiceMapper {

    @Mapping(target = "invoiceFileName", ignore = true)
    @Mapping(target = "invoiceItems", ignore = true)
    InvoiceResponse map(Invoice invoice);

    @Mapping(target = "planName", source = "invoiceItem.plan.name")
    InvoiceItemResponse map(InvoiceItem invoiceItem);
}
