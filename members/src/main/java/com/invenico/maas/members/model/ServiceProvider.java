package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.ServiceProviderType;
import com.invenico.maas.usermanager.model.User;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "service_provider")
public class ServiceProvider extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_number", length = 16)
    private String idNumber;

    @Column(name = "name", length = 64, nullable = false)
    private String name;

    @Column(name = "speciality")
    private String speciality;

    @Embedded
    private BankingDetail bankingDetail;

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

    @OneToOne
    @JoinColumn(name = "user_id")
    private User adminUser;

}
