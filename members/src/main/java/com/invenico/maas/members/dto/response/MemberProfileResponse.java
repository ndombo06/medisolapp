package com.invenico.maas.members.dto.response;

import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MaritalStatus;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.model.Address;
import com.invenico.maas.members.model.Allocation;
import com.invenico.maas.members.model.NextOfKin;
import com.invenico.maas.members.model.Plan;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MemberProfileResponse {

    private String title;

    private String memberNumber;

    private String firstName;

    private String surname;

    private Gender gender;

    private MaritalStatus maritalStatus;

    private String idNumber;

    private String passportNumber;

    private String email;

    private String mobileNumber;

    private LocalDate dob;

    private Plan plan;

    private BigDecimal balance;

    private Allocation allocation;

    private LocalDate joinDate;

    private Address physicalAddress;

    private Address postalAddress;

    private MemberStatus status;

    private NextOfKin nextOfKin;

    private ServiceProviderSummary serviceProvider;

}
