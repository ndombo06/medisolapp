package com.invenico.maas.billing.api;

import com.invenico.maas.billing.dto.request.MakeIndividualPaymentRequest;
import com.invenico.maas.billing.dto.request.MakePaymentRequest;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.billing.service.PaymentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/payments")
public class PaymentRestController {

    private final PaymentService paymentService;

    public PaymentRestController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/employer-payment")
    public Payment makePayment(@RequestBody MakePaymentRequest makePaymentRequest) {
        return paymentService.makePayment(makePaymentRequest);
    }

    @PostMapping("/individual-payment")
    public Payment makePayment(@RequestBody MakeIndividualPaymentRequest request) {
        return paymentService.makePayment(request);
    }

    @GetMapping("/invoices/{invoiceId}/{page}/{size}")
    public Page<Payment> getPaymentsByInvoice(@PathVariable Long invoiceId,
                                              @PathVariable int page,
                                              @PathVariable int size) {
        return paymentService.findAllPaymentsByInvoiceId(invoiceId, PageRequest.of(page, size));
    }

    @GetMapping("/employers/{employerId}/{page}/{size}")
    public Page<Payment> getPaymentsByEmployer(@PathVariable Long employerId,
                                               @PathVariable int page,
                                               @PathVariable int size) {
        return paymentService.findAllPaymentsByEmployerId(employerId, PageRequest.of(page, size));
    }

    @GetMapping("/individual/{individualId}/{page}/{size}")
    public Page<Payment> getPaymentsByIndividual(@PathVariable Long individualId,
                                                 @PathVariable int page,
                                                 @PathVariable int size) {
        return paymentService.findAllPaymentsByIndividualId(individualId, PageRequest.of(page, size));
    }

    @GetMapping("/{page}/{size}")
    public Page<Payment> getAllPayments(@PathVariable int page,
                                        @PathVariable int size) {
        return paymentService.findAllPayments(PageRequest.of(page, size));
    }

    @GetMapping("/{paymentId}")
    public Payment getPaymentById(@PathVariable long paymentId){
        return paymentService.findById(paymentId);
    }


}
