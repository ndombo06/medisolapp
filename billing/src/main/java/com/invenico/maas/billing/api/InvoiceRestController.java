package com.invenico.maas.billing.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.billing.dto.response.InvoiceResponse;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.service.InvoiceService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/invoices")
@RequiredArgsConstructor
public class InvoiceRestController {

    private final InvoiceService invoiceService;

    @GetMapping("/{invoiceId}")
    public InvoiceResponse getInvoiceById(@PathVariable Long invoiceId) {
        return invoiceService.findInvoiceById(invoiceId);
    }

    @GetMapping("/member/{memberId}/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('READ_INVOICE', 'SUPER_ADMIN', 'ADMIN', 'AGENT','SERVICE_PROVIDER')")
    public Page<InvoiceResponse> getAllInvoicesByMemberId(@PathVariable Long memberId,
                                                          @RequestParam(required = false) InvoiceStatus status,
                                                          @PathVariable int page,
                                                          @PathVariable int size) {
        return invoiceService.findAllInvoicesByMemberId(memberId, status, PageRequest.of(page, size));
    }

    @GetMapping("/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('READ_INVOICE', 'SUPER_ADMIN', 'ADMIN', 'AGENT','SERVICE_PROVIDER')")
    public Page<InvoiceResponse> getAllInvoices(@RequestParam(required = false) InvoiceStatus status,
                                                @PathVariable int page,
                                                @PathVariable int size) {
        return invoiceService.findAll(status, PageRequest.of(page, size));
    }

    @PostMapping("/{invoiceId}/resend")
    @Audit(resource = "Invoicing", action = "Resend Invoice", actionType = ActionType.READ)
    public InvoiceResponse resendInvoice(@PathVariable Long invoiceId,
                                         HttpServletRequest servletRequest) {
        return invoiceService.resendInvoice(invoiceId, servletRequest);
    }

    @GetMapping("/member-profile/{page}/{size}")
    @PreAuthorize("hasAnyAuthority('MEMBER', 'VENDOR')")
    public Page<InvoiceResponse> getAllMemberInvoices(@PathVariable int page,
                                                      @PathVariable int size,
                                                      @RequestParam(required = false) InvoiceStatus status) {
        return invoiceService.findAllMemberInvoices(PageRequest.of(page, size), status);
    }
}
