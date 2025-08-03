package com.invenico.maas.usermanager.model;


import static java.util.Objects.isNull;

import com.invenico.maas.commons.model.BaseEntity;
import com.invenico.maas.usermanager.dto.CreateGroupCommand;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.Hibernate;

@Getter
@Setter
@Entity
@Table(name = "user_group", indexes = {
        @Index(name = "idx_user_group_id", columnList = "id"),
        @Index(name = "idx_user_group_name", columnList = "name"),
        @Index(name = "idx_user_group_date_created", columnList = "dateCreated")
})
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Group extends BaseEntity {

    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;

    @Lob
    @Column
    private String description;

    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.DETACH, CascadeType.MERGE,
            CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinTable(name = "permission_group", indexes = {
            @Index(name = "idx_permission_group_group_id", columnList = "group_id"),
            @Index(name = "idx_permission_group_permission_id", columnList = "permission_id"),
    }, joinColumns = {
            @JoinColumn(name = "group_id", referencedColumnName = "id")}, inverseJoinColumns = {
            @JoinColumn(name = "permission_id", referencedColumnName = "id")})
    private List<UserPermission> permissions;

    public List<UserPermission> getPermissions() {

        if (isNull(permissions)) {
            permissions = new ArrayList<>();
        }
        return permissions;
    }

    public static Group fromCommand(CreateGroupCommand createDto) {

        if (createDto == null) {
            return null;
        }
        Group group = new Group();
        group.update(createDto);

        return group;
    }


    public void update(CreateGroupCommand updateDto) {
        this.name = updateDto.getName();
        this.description = updateDto.getDescription();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Group group = (Group) o;
        return id != null && Objects.equals(id, group.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
