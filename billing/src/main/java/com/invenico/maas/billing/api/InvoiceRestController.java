package com.invenico.maas.billing.api;

import com.invenico.maas.billing.dto.response.InvoiceResponse;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.service.InvoiceService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/invoices")
public class InvoiceRestController {

    private final InvoiceService invoiceService;

    public InvoiceRestController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/{invoiceId}")
    public InvoiceResponse getInvoiceById(@PathVariable Long invoiceId) {
        return invoiceService.findInvoiceById(invoiceId);
    }

    @GetMapping("/employer/{employerId}/{page}/{size}")
    public Page<InvoiceResponse> getAllInvoicesByEmployerId(@PathVariable Long employerId,
                                                            @RequestParam(required = false) InvoiceStatus status,
                                                            @PathVariable int page,
                                                            @PathVariable int size) {
        return invoiceService.findAllInvoicesByEmployerId(employerId, status, PageRequest.of(page, size));
    }

    @GetMapping("/individual/{individualId}/{page}/{size}")
    public Page<InvoiceResponse> getAllInvoicesByIndividualId(@PathVariable Long individualId,
                                                              @RequestParam(required = false) InvoiceStatus status,
                                                              @PathVariable int page,
                                                              @PathVariable int size) {
        return invoiceService.findAllInvoicesByIndividualId(individualId, status, PageRequest.of(page, size));
    }

    @GetMapping("/{page}/{size}")
    public Page<InvoiceResponse> getAllInvoices(@RequestParam(required = false) InvoiceStatus status,
                                                @PathVariable int page,
                                                @PathVariable int size){
        return invoiceService.findAll(status, PageRequest.of(page, size));
    }

    @PostMapping("/{invoiceId}/resend")
    public InvoiceResponse resendInvoice(@PathVariable Long invoiceId,
                                         HttpServletRequest servletRequest){
        return invoiceService.resendInvoice(invoiceId, servletRequest);
    }
}
