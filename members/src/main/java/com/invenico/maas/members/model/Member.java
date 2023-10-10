package com.invenico.maas.members.model;

import static java.util.Objects.isNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MaritalStatus;
import com.invenico.maas.members.enums.MemberStatus;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.Hibernate;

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

    @Column(name = "telephone")
    private String telephone;

    @Embedded
    private BankingDetail bankingDetail;


    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    @Column(nullable = false)
    private LocalDate dob;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "plan_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Plan plan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Employer employer;

    @OneToOne
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Individual individual;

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

    @Column(name = "pre_existing_condition")
    private boolean preExistingCondition;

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
