package com.invenico.maas.commons.model;

import com.invenico.maas.commons.enums.Parameters;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "system_config", indexes = {
        @Index(name = "idx_system_config_id", columnList = "id"),
        @Index(name = "idx_system_config_created_date", columnList = "createdDate"),
        @Index(name = "idx_system_config_parameter", columnList = "parameter"),
})
public class SystemConfigs extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private Parameters parameter;

    @Column(nullable = false)
    private String value;

    public String parameterName() {
        return parameter.getDesc();
    }

}
