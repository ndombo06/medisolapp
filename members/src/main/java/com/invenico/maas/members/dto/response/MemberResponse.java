package com.invenico.maas.members.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.model.Address;
import com.invenico.maas.members.model.CashFuneralCover;
import com.invenico.maas.members.model.MemberTerminationDetails;
import lombok.Data;

import java.time.LocalDate;

@Data
public class MemberResponse {
    private Long id;

    private String memberNumber;

    private String idNumber;

    private String surname;

    private String firstName;

    private Gender gender;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dob;

    private Address physicalAddress;

    private String mobileNumber;

    private Relationship relationship;

    private MemberResponse householdHead;

    private LocalDate joinDate;

    private String email;

    private PlanSummary plan;

    private MemberStatus status;

    private MemberTerminationDetails terminationDetails;

    private ServiceProviderSummary serviceProvider;

    private String memberImageFileName;

    private String idFrontImageFileName;

    private String idBackImageFileName;

    private int remainingVisits;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate nextBillingDate;

    private SmeSummaryResponse vendorDetails;

    private CashFuneralCover cashFuneralCover;
}
