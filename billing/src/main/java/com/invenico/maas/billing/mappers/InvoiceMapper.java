package com.invenico.maas.billing.mappers;

import com.invenico.maas.billing.dto.response.InvoiceResponse;
import com.invenico.maas.billing.model.Invoice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface InvoiceMapper {

    @Mapping(target = "invoiceType", source = "invoice", qualifiedByName = "getInvoiceType")
    @Mapping(target = "planName", source = "invoice", qualifiedByName = "getPlanName")
    @Mapping(target = "invoiceFileName", ignore = true)
    InvoiceResponse map(Invoice invoice);

    @Named("getPlanName")
    default String getPlanName(Invoice invoice) {
        return invoice.getPlanName() != null ? invoice.getPlanName().getDesc() : null;
    }

    @Named("getInvoiceType")
    default String getInvoiceType(Invoice invoice) {
        return invoice.getInvoiceType() != null ? invoice.getInvoiceType().getDescription() : null;
    }
}
