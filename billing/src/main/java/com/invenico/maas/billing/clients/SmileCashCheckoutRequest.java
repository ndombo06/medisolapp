package com.invenico.maas.billing.clients;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmileCashCheckoutRequest {

    private String orderReference;
    private Double amount;
    private String returnUrl;
    private String resultUrl;
    private String itemName;
    private String itemDescription;
    private String currencyCode;
    private String firstName;
    private String lastName;
    private String mobilePhoneNumber;
    private String email;
    private String zbWalletMobile;
}
