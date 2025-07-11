package com.invenico.maas.billing.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

import static java.util.Objects.nonNull;

@Data
public class InvoiceItemResponse {

    @JsonIgnore
    private String memberNumber;

    private String planName;

    private BigDecimal amount = BigDecimal.ZERO;

    private String memberName;

    private Long id;

    @JsonProperty(value = "itemDescription")
    private String getItemDescription() {
        if (nonNull(memberNumber)) {
            return memberName + " : " + memberNumber;
        } else {
            return memberName;
        }
    }
}
