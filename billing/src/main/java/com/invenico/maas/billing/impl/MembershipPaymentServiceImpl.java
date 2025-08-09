package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.dto.request.PayMembershipPaymentReq;
import com.invenico.maas.billing.dto.response.BaseResponse;
import com.invenico.maas.billing.dto.response.PaymentProcessingResponse;
import com.invenico.maas.billing.dto.response.PaymentResponse;
import com.invenico.maas.billing.dto.response.ValidateMembershipResponse;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.MembershipPaymentService;
import com.invenico.maas.billing.service.PaymentService;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.members.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class MembershipPaymentServiceImpl implements MembershipPaymentService {

    private static final Pattern MEMBERSHIP_PATTERN = Pattern.compile("^2\\d{11}$");

    private final InvoiceRepository invoiceRepository;

    private final MemberRepository memberRepository;

    private final PaymentService paymentService;

    @Override
    public BaseResponse<ValidateMembershipResponse> validate(final String memberNumber) {

        if (isNotValid(memberNumber)) {
            return BaseResponse.with(HttpStatus.BAD_REQUEST, "Invalid member number");
        }

        if (!memberRepository.existsByMemberNumber(memberNumber)) {
            return BaseResponse.with(HttpStatus.NOT_FOUND, "Member account not found");
        }

        final ValidateMembershipResponse invoiceValidation = invoiceRepository.findUnpaidInvoice(memberNumber);
        if (invoiceValidation == null) {
            return BaseResponse.with(HttpStatus.OK, "No pending invoice");
        }

        return BaseResponse.with(HttpStatus.OK, "Pending invoice found", invoiceValidation);
    }

    @Override
    public BaseResponse<PaymentProcessingResponse> pay(final PayMembershipPaymentReq request) {

        if (isNotValid(request.getMemberNumber())) {
            return BaseResponse.with( HttpStatus.BAD_REQUEST, "Invalid member number");
        }

        if (StringUtils.isBlank(request.getInvoiceNumber())) {
            return BaseResponse.with( HttpStatus.BAD_REQUEST, "Invalid invoice number");
        }

        try {
            final Invoice invoice = invoiceRepository.findByMemberNumberAndInvoiceNumber(request.getInvoiceNumber(),
                            request.getMemberNumber())
                    .orElseThrow(() -> new InvalidRequestException("Invoice not found"));

            final PaymentProcessingResponse response = paymentService.makeInvoicePayment(invoice);

            return BaseResponse.with(HttpStatus.OK, "Payment successful initiated", response);

        } catch (final Exception e) {
            return BaseResponse.with(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public BaseResponse<PaymentResponse> statusCheck(final String transactionReference) {
        try {
            final PaymentResponse paymentResponse =
                    paymentService.findByTransactionReference(transactionReference);

            return BaseResponse.with(HttpStatus.OK, "Requests successfully processed", paymentResponse);

        } catch (final Exception e) {
            return BaseResponse.with(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    public boolean isNotValid(String membershipNumber) {
        if (membershipNumber == null) {
            return true;
        }
        return !MEMBERSHIP_PATTERN.matcher(membershipNumber).matches();
    }
}
