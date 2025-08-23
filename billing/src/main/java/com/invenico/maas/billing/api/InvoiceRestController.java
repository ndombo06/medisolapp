package com.invenico.maas.billing.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.billing.dto.response.InvoiceResponse;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.usermanager.permissions.CanReadInvoice;
import com.invenico.maas.usermanager.permissions.CanReadMemberProfile;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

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
    @CanReadInvoice
    public Page<InvoiceResponse> getAllInvoicesByMemberId(@PathVariable Long memberId,
                                                          @RequestParam(required = false) InvoiceStatus status,
                                                          @PathVariable int page,
                                                          @PathVariable int size) {
        return invoiceService.findAllInvoicesByMemberId(memberId, status, PageRequest.of(page, size));
    }

    @GetMapping("/{page}/{size}")
    @CanReadInvoice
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
    @CanReadMemberProfile
    public Page<InvoiceResponse> getAllMemberInvoices(@PathVariable int page,
                                                      @PathVariable int size,
                                                      @RequestParam(required = false) InvoiceStatus status) {
        return invoiceService.findAllMemberInvoices(PageRequest.of(page, size), status);
    }
}