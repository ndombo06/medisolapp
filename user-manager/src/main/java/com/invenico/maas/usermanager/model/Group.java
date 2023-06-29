package com.invenico.maas.usermanager.model;


import com.invenico.maas.commons.model.BaseEntity;
import com.invenico.maas.usermanager.dto.CreateGroupCommand;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.Hibernate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static java.util.Objects.isNull;

@Getter
@Setter
@Entity
@Table(name = "user_group")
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

    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(name = "permission_group", joinColumns = {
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
