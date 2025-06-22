package com.invenico.maas.billing.api;

import com.invenico.maas.billing.dto.request.MakePaymentRequest;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.billing.service.PaymentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/payments")
public class PaymentRestController {

    private final PaymentService paymentService;

    public PaymentRestController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/subscription-payment")
    public Payment makePayment(@RequestBody MakePaymentRequest request) {
        return paymentService.makePayment(request);
    }

    @GetMapping("/invoices/{invoiceId}/{page}/{size}")
    public Page<Payment> getPaymentsByInvoice(@PathVariable Long invoiceId,
                                              @PathVariable int page,
                                              @PathVariable int size) {
        return paymentService.findAllPaymentsByInvoiceId(invoiceId, PageRequest.of(page, size));
    }

    @GetMapping("/member/{memberId}/{page}/{size}")
    public Page<Payment> getPaymentsByMember(@PathVariable Long memberId,
                                             @PathVariable int page,
                                             @PathVariable int size) {
        return paymentService.findAllPaymentByMemberId(memberId, PageRequest.of(page, size));
    }

    @GetMapping("/{page}/{size}")
    public Page<Payment> getAllPayments(@PathVariable int page,
                                        @PathVariable int size) {
        return paymentService.findAllPayments(PageRequest.of(page, size));
    }

    @GetMapping("/{paymentId}")
    public Payment getPaymentById(@PathVariable long paymentId) {
        return paymentService.findById(paymentId);
    }


}
