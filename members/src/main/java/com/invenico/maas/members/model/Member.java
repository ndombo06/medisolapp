package com.invenico.maas.members.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.usermanager.model.User;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.Hibernate;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "member", indexes = {
        @Index(name = "idx_member_id", columnList = "id"),
        @Index(name = "idx_member_member_number", columnList = "member_number"),
        @Index(name = "idx_member_id_number", columnList = "id_number"),
        @Index(name = "idx_member_plan_id", columnList = "plan_id"),
        @Index(name = "idx_member_service_provider_id", columnList = "service_provider_id"),
        @Index(name = "idx_member_household_head_id", columnList = "household_head_id"),
        @Index(name = "idx_member_agent_id", columnList = "agent_id"),
        @Index(name = "idx_member_first_name", columnList = "firstName"),
        @Index(name = "idx_member_mobile_number", columnList = "mobileNumber"),
        @Index(name = "idx_member_surname", columnList = "surname"),
        @Index(name = "idx_member_relationship", columnList = "relationship"),
        @Index(name = "idx_member_created_date", columnList = "createdDate"),
        @Index(name = "idx_member_next_billing_date", columnList = "nextBillingDate"),
        @Index(name = "idx_member_next_sme_billing_date", columnList = "nextSmeBillingDate"),
        @Index(name = "idx_member_next_funeral_cover_billing_date", columnList = "nextFuneralCoverBillingDate"),
        @Index(name = "idx_member_status", columnList = "status"),
        @Index(name = "idx_member_funeral_cover_status", columnList = "funeral_cover_status"),
        @Index(name = "idx_member_funeral_cover_acceptance_date", columnList = "funeral_cover_acceptance_date"),
        @Index(name = "idx_member_funeral_cover_waiting_period_end", columnList = "funeral_cover_waiting_period_end")
})
public class Member extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_number", unique = true, updatable = false, nullable = false)
    private String memberNumber;

    @Column(name = "id_number", length = 16)
    private String idNumber;

    @Column(nullable = false)
    private String surname;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private Gender gender;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    @Column(nullable = false)
    private LocalDate dob;

    @AttributeOverrides(value = {
            @AttributeOverride(name = "street", column = @Column(name = "physical_address_street")),
            @AttributeOverride(name = "suburb", column = @Column(name = "physical_address_suburb")),
            @AttributeOverride(name = "city", column = @Column(name = "physical_address_city"))
    })
    private Address physicalAddress;

    private String mobileNumber;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Relationship relationship;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "household_head_id")
    private Member householdHead;

    @Column(nullable = false, updatable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate joinDate;

    @Column(name = "email")
    private String email;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "plan_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Plan plan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Agent agent;

    private int remainingVisits;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate lastResetDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate nextBillingDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate nextFuneralCoverBillingDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate nextSmeBillingDate;

    @Enumerated(EnumType.STRING)
    private MemberStatus status;

    @Embedded
    private MemberTerminationDetails terminationDetails;

    @ElementCollection
    @CollectionTable(name = "previous_membership_scheme", joinColumns = @JoinColumn(name = "member_id"))
    private Set<PreviousMembershipScheme> previousMembershipSchemes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_provider_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ServiceProvider serviceProvider;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "pre_existing_condition")
    private boolean preExistingCondition;

    private String memberImageFileName;

    private String idFrontImageFileName;

    private String idBackImageFileName;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate deceasedDate;

    private boolean upgradedFromDependent;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate upgradeDate;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "funeralCoverStatus", column = @Column(name = "funeral_cover_status")),
            @AttributeOverride(name = "acceptanceDate", column = @Column(name = "funeral_cover_acceptance_date")),
            @AttributeOverride(name = "waitingPeriodEnd", column = @Column(name = "funeral_cover_waiting_period_end"))
    })
    private CashFuneralCover cashFuneralCover;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Member member = (Member) o;
        return getId() != null && Objects.equals(getId(), member.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public String getName() {
        return getSurname() + " " + getFirstName();
    }
}
