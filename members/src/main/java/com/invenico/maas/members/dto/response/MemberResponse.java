package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.model.Address;
import com.invenico.maas.members.model.MemberTerminationDetails;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MemberResponse {
    private Long id;

    private String memberNumber;

    private String idNumber;

    private String surname;

    private String firstName;

    private Gender gender;

    private LocalDate dob;

    private Address physicalAddress;

    private String mobileNumber;

    private Relationship relationship;

    private MemberResponse householdHead;

    private LocalDate joinDate;

    private String email;

    private PlanSummary plan;

    private BigDecimal balance;

    private MemberStatus status;

    private MemberTerminationDetails terminationDetails;

    private ServiceProviderSummary serviceProvider;

    private String memberImageFileName;

    private String idFrontImageFileName;

    private String idBackImageFileName;
}
