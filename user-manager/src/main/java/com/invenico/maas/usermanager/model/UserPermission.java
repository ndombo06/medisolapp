package com.invenico.maas.usermanager.model;

import jakarta.persistence.*;

import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Entity
@Table(name = "permission", indexes = {
        @Index(name = "idx_permission_id", columnList = "id"),
        @Index(name = "idx_permission_authority", columnList = "authority"),
})
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserPermission {

    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String authority;

    @Lob
    @Column
    private String description;

    @Embedded
    private PermissionCategory category;

    public static UserPermission create(SystemPermissions permission) {
        return UserPermission
                .builder()
                .authority(permission.name())
                .description(permission.name().replace("_", " ").toLowerCase())
                .category(new PermissionCategory(permission.getPermissionCategory()))
                .build();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        UserPermission that = (UserPermission) o;
        return authority.equals(that.authority);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), authority);
    }
}
