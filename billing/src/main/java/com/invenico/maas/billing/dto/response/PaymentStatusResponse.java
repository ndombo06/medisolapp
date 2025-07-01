package com.invenico.maas.billing.dto.response;


import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.ToString;

@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "merchantId",
        "reference",
        "orderReference",
        "itemName",
        "amount",
        "currency",
        "paymentOption",
        "status",
        "createdDate",
        "returnUrl",
        "resultUrl",
        "clientFee",
        "merchantFee"
})

public class PaymentStatusResponse {

    @JsonProperty("merchantId")
    private String merchantId;
    @JsonProperty("reference")
    private String reference;
    @JsonProperty("orderReference")
    private String orderReference;
    @JsonProperty("itemName")
    private String itemName;
    @JsonProperty("amount")
    private BigDecimal amount;
    @JsonProperty("currency")
    private String currency;
    @JsonProperty("paymentOption")
    private String paymentOption;
    @JsonProperty("status")
    private String status;
    @JsonProperty("createdDate")
    private String createdDate;
    @JsonProperty("returnUrl")
    private String returnUrl;
    @JsonProperty("resultUrl")
    private String resultUrl;
    @JsonProperty("clientFee")
    private BigDecimal clientFee;
    @JsonProperty("merchantFee")
    private BigDecimal merchantFee;
    @JsonIgnore
    private Map<String, Object> additionalProperties = new LinkedHashMap<>();

    @JsonProperty("merchantId")
    public String getMerchantId() {
        return merchantId;
    }

    @JsonProperty("merchantId")
    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    @JsonProperty("reference")
    public String getReference() {
        return reference;
    }

    @JsonProperty("reference")
    public void setReference(String reference) {
        this.reference = reference;
    }

    @JsonProperty("orderReference")
    public String getOrderReference() {
        return orderReference;
    }

    @JsonProperty("orderReference")
    public void setOrderReference(String orderReference) {
        this.orderReference = orderReference;
    }

    @JsonProperty("itemName")
    public String getItemName() {
        return itemName;
    }

    @JsonProperty("itemName")
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    @JsonProperty("amount")
    public BigDecimal getAmount() {
        return amount;
    }

    @JsonProperty("amount")
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    @JsonProperty("currency")
    public String getCurrency() {
        return currency;
    }

    @JsonProperty("currency")
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    @JsonProperty("paymentOption")
    public String getPaymentOption() {
        return paymentOption;
    }

    @JsonProperty("paymentOption")
    public void setPaymentOption(String paymentOption) {
        this.paymentOption = paymentOption;
    }

    @JsonProperty("status")
    public String getStatus() {
        return status;
    }

    @JsonProperty("status")
    public void setStatus(String status) {
        this.status = status;
    }

    @JsonProperty("createdDate")
    public String getCreatedDate() {
        return createdDate;
    }

    @JsonProperty("createdDate")
    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    @JsonProperty("returnUrl")
    public String getReturnUrl() {
        return returnUrl;
    }

    @JsonProperty("returnUrl")
    public void setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
    }

    @JsonProperty("resultUrl")
    public String getResultUrl() {
        return resultUrl;
    }

    @JsonProperty("resultUrl")
    public void setResultUrl(String resultUrl) {
        this.resultUrl = resultUrl;
    }

    @JsonProperty("clientFee")
    public BigDecimal getClientFee() {
        return clientFee;
    }

    @JsonProperty("clientFee")
    public void setClientFee(BigDecimal clientFee) {
        this.clientFee = clientFee;
    }

    @JsonProperty("merchantFee")
    public BigDecimal getMerchantFee() {
        return merchantFee;
    }

    @JsonProperty("merchantFee")
    public void setMerchantFee(BigDecimal merchantFee) {
        this.merchantFee = merchantFee;
    }

    @JsonAnyGetter
    public Map<String, Object> getAdditionalProperties() {
        return this.additionalProperties;
    }

    @JsonAnySetter
    public void setAdditionalProperty(String name, Object value) {
        this.additionalProperties.put(name, value);
    }

}
