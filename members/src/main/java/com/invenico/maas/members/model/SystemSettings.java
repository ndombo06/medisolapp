package com.invenico.maas.members.model;

import com.invenico.maas.commons.model.AbstractAuditingEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "system_setting", indexes = {
        @Index(name = "idx_system_setting_id", columnList = "id"),
        @Index(name = "idx_system_setting_created_date", columnList = "createdDate"),
        @Index(name = "idx_system_setting_parameter", columnList = "parameter"),
})
public class SystemSettings extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String parameter;

    @Column(nullable = false)
    private String value;

    public SystemSettings(String parameter) {
        this.parameter = parameter;
    }
}
