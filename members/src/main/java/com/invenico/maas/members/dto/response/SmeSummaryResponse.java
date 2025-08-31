package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.enums.PlaceOfTradeType;
import com.invenico.maas.members.enums.SpecialQuota;
import com.invenico.maas.members.enums.SmeStatus;
import lombok.Data;

@Data
public class SmeSummaryResponse {

    private String placeOfTrade;

    private PlaceOfTradeType placeOfTradeType;

    private String typeOfTrade;

    private SpecialQuota specialQuota;

    private SmeStatus vendorStatus;
}