package com.invenico.maas.members.repository.projections;

import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.Relationship;

import java.time.LocalDate;

public interface MemberProjection {

    Long getId();

    String getMemberNumber();

    String getIdNumber();

    String getSurname();

    String getFirstName();

    Gender getGender();

    LocalDate getDob();

    AddressProjection getPhysicalAddress();

    String getMobileNumber();

    Relationship getRelationship();

//    MemberProjection getHouseholdHead();

    LocalDate getJoinDate();

    String getEmail();

//    PlanProjection getPlan();

    MemberStatus getStatus();

//    ServiceProviderProjection getServiceProvider();

    String getMemberImageFileName();

    String getIdFrontImageFileName();

    String getIdBackImageFileName();

    int getRemainingVisits();

    LocalDate getNextBillingDate();

//    VendorProjection getVendor();
}
