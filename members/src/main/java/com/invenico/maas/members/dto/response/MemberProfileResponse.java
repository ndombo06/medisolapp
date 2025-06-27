package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MaritalStatus;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.model.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class MemberProfileResponse {

    private String memberNumber;

    private String firstName;

    private String surname;

    private Gender gender;

    private String idNumber;

    private String email;

    private String mobileNumber;

    private LocalDate dob;

    private PlanSummary plan;

    private BigDecimal balance;

    private Allocation allocation;

    private LocalDate joinDate;

    private Address physicalAddress;

    private MemberStatus status;

    private ServiceProviderSummary serviceProvider;

    private List<BenefitSummary> benefits;

    private String memberImageFileName;

    private String idFrontImageFileName;

    private String idBackImageFileName;
}
