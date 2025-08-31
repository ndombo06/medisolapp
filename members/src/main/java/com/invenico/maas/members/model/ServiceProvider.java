package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.AgentStatus;
import com.invenico.maas.members.enums.ServiceProviderType;
import com.invenico.maas.usermanager.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "service_provider", indexes = {
        @Index(name = "idx_service_provider_id", columnList = "id"),
        @Index(name = "idx_service_provider_status", columnList = "status"),
        @Index(name = "idx_service_provider_created_date", columnList = "createdDate"),
})
public class ServiceProvider extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 64, nullable = false)
    private String name;

    @Column(name = "speciality")
    private String speciality;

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

    @Column(name = "email")
    private String email;

    @Column(name = "mobile_number", length = 16)
    private String mobileNumber;

    @Column(name = "telephone_number", length = 16)
    private String telephoneNumber;

    @Column(name = "ah_foz")
    private String aHFozNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private ServiceProviderType serviceProviderType;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User adminUser;

    @Enumerated(EnumType.STRING)
    private AgentStatus status = AgentStatus.ACTIVE;

}
