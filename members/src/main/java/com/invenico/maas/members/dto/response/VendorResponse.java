package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.PlaceOfTradeType;
import com.invenico.maas.members.enums.SpecialQuota;
import com.invenico.maas.members.enums.VendorStatus;
import com.invenico.maas.members.model.Address;
import com.invenico.maas.members.model.SubscriptionDetails;
import lombok.Data;

@Data
public class VendorResponse {

    private String id;

    private VendorStatus vendorStatus;

    private SubscriptionDetails subscription;

    private String firstName;

    private String lastName;

    private String middleName;

    private Gender gender;

    private String idNumber;

    private String mobileNumber;

    private Address address;

    private String email;

    private String placeOfTrade;

    private PlaceOfTradeType placeOfTradeType;

    private String typeOfTrade;

    private SpecialQuota specialQuota;

    private String username;

    private String memberNumber;

}