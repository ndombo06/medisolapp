package com.invenico.maas.members.dto.request;

import com.invenico.maas.members.enums.PlaceOfTradeType;
import com.invenico.maas.members.enums.SpecialQuota;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpgradeMemberToVendorRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Place of trade is required")
    private String placeOfTrade;

    @NotNull(message = "Place of trade type is required")
    private PlaceOfTradeType placeOfTradeType;

    private String typeOfTrade;

    @NotNull(message = "Special quota is required")
    private SpecialQuota specialQuota;
}