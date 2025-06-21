package com.invenico.maas.members.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MaritalStatus;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.usermanager.model.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.Hibernate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import static java.util.Objects.isNull;

@Getter
@Setter
@ToString
@Entity
@Table(name = "member")
public class Member extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title")
    private String title;

    @Column(name = "member_number")
    private String memberNumber;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String surname;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private MaritalStatus maritalStatus;

    @Column(name = "id_number", length = 16)
    private String idNumber;

    @Column(name = "passport_number", length = 16)
    private String passportNumber;

    @Column(name = "email", nullable = false)
    @Email
    private String email;

    @Column(name = "mobile_number", nullable = false)
    private String mobileNumber;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    @Column(nullable = false)
    private LocalDate dob;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "plan_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Plan plan;

    @DecimalMin("0.00")
    private BigDecimal balance;

    @Embedded
    private Allocation allocation;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate joinDate;

    @AttributeOverrides(value = {
            @AttributeOverride(name = "street", column = @Column(name = "physical_address_street")),
            @AttributeOverride(name = "suburb", column = @Column(name = "physical_address_suburb")),
            @AttributeOverride(name = "city", column = @Column(name = "physical_address_city"))
    })
    private Address physicalAddress;

    @AttributeOverrides(value = {
            @AttributeOverride(name = "street", column = @Column(name = "postal_address_street")),
            @AttributeOverride(name = "suburb", column = @Column(name = "postal_address_suburb")),
            @AttributeOverride(name = "city", column = @Column(name = "postal_address_city"))
    })
    private Address postalAddress;

    @Enumerated(EnumType.STRING)
    private MemberStatus status;

    @Column(name = "waiting_period_enabled")
    private boolean waitingPeriodEnabled;

    @Embedded
    private MemberTerminationDetails terminationDetails;

    @Embedded
    private NextOfKin nextOfKin;

    @ElementCollection
    @CollectionTable(name = "previous_membership_scheme", joinColumns = @JoinColumn(name = "member_id"))
    private Set<PreviousMembershipScheme> previousMembershipSchemes;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "service_provider_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ServiceProvider serviceProvider;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "pre_existing_condition")
    private boolean preExistingCondition;

    private String memberImageFileName;

    private String idFrontImageFileName;

    private String idBackImageFileName;

    public Set<PreviousMembershipScheme> getPreviousMembershipSchemes() {
        if(isNull(previousMembershipSchemes)){
            this.previousMembershipSchemes = new HashSet<>();
        }
        return previousMembershipSchemes;
    }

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
