package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import com.invenico.maas.members.enums.AgentStatus;
import com.invenico.maas.usermanager.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "agent", indexes = {
        @Index(name = "idx_agent_id", columnList = "id"),
        @Index(name = "idx_agent_created_date", columnList = "createdDate"),
        @Index(name = "idx_agent_user_id", columnList = "user_id"),
        @Index(name = "idx_agent_service_provider_id", columnList = "service_provider_id"),
        @Index(name = "idx_agent_status", columnList = "status")
})
public class Agent  extends AbstractAuditingEntity {
    @Id
    private String id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "service_provider_id")
    private ServiceProvider serviceProvider;

    @Enumerated(EnumType.STRING)
    private AgentStatus status;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String reason;

    @Embedded
    private Address address;

    @Column(name = "mobile_number")
    private String mobileNumber;
}
