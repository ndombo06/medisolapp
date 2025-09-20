package com.invenico.maas.members.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.model.Address;
import com.invenico.maas.members.model.CashFuneralCover;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class MemberProfileResponse {

    private Long id;

    private String memberNumber;

    private String firstName;

    private String surname;

    private Gender gender;

    private String idNumber;

    private String email;

    private String mobileNumber;

    private LocalDate dob;

    private PlanSummary plan;

    private int remainingVisits;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate nextBillingDate;

    private LocalDate joinDate;

    private Address physicalAddress;

    private MemberStatus status;

    private ServiceProviderSummary serviceProvider;

    private List<BenefitSummary> benefits;

    private String memberImageFileName;

    private String idFrontImageFileName;

    private String idBackImageFileName;

    private CashFuneralCover cashFuneralCover;
}
