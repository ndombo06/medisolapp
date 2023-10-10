package com.invenico.maas.members.model;

import static java.util.Objects.isNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MaritalStatus;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.Relationship;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.Hibernate;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@ToString
@Entity
@Table(name = "dependent")
public class Dependent extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", length = 32, nullable = false)
    private String firstName;

    @Column(name = "member_number", unique = true)
    private String memberNumber;

    @Column(name = "last_name", length = 32, nullable = false)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "sex", length = 8, nullable = false)
    private Gender gender;

    @Column(nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dateOfBirth;

    @Column(name = "id_number", nullable = false)
    private String idNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Relationship relationship;

    @ManyToOne(optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @ToString.Exclude
    private Member member;

    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_id")
    private Plan plan;

    @Column(name = "marital_status", nullable = false)
    private MaritalStatus maritalStatus;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate joinedDate;

    @Column(name = "waiting_period_enabled")
    private boolean waitingPeriodEnabled;

    @Column(name = "member_status")
    @Enumerated(EnumType.STRING)
    private MemberStatus memberStatus;

    @Embedded
    private MemberTerminationDetails terminationDetails;

    @ElementCollection
    @CollectionTable(name = "dependent_previous_membership_scheme", joinColumns = @JoinColumn(name = "member_id"))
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
        Dependent dependent = (Dependent) o;
        return getId() != null && Objects.equals(getId(), dependent.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public String getName() {
        return getLastName() + " " + getFirstName();
    }
}
