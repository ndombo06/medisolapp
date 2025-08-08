package com.invenico.maas.usermanager.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.invenico.maas.commons.model.BaseEntity;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;
import com.invenico.maas.usermanager.dto.CreateUserCommand;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static java.util.Objects.nonNull;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "user",
        indexes = {
                @Index(name = "idx_user_id", columnList = "id"),
                @Index(name = "idx_user_email", columnList = "email"),
                @Index(name = "idx_user_service_provider_id", columnList = "service_provider_id"),
                @Index(name = "idx_user_member_id", columnList = "member_id"),
                @Index(name = "idx_user_username", columnList = "username"),
                @Index(name = "idx_user_group_id", columnList = "group_id"),
                @Index(name = "idx_user_date_created", columnList = "dateCreated")
        }
)
public class User extends BaseEntity implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "username", unique = true, nullable = false)
    private String username;

    @JsonIgnore
    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "email")
    private String email;

    @Column(name = "enabled")
    private boolean enabled;

    private boolean verified = true;

    @Column(name = "account_non_locked")
    private boolean accountNonLocked;

    @JsonIgnoreProperties({"permissions"})
    @ManyToOne(optional = false)
    @JoinColumn(foreignKey = @ForeignKey(name = "FK_user_group"), name = "group_id")
    private Group group;

    @JsonIgnore
    private boolean passwordGenerated;

    @Column(name = "service_provider_id")
    private Long serviceProviderId;

    @Column(name = "member_id")
    private Long memberId;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> grantedAuthorities = new ArrayList<>();
        grantedAuthorities.add(new SimpleGrantedAuthority(group.getName()));

        group.getPermissions()
                .forEach(permission -> grantedAuthorities.add(new SimpleGrantedAuthority(permission.getAuthority())));

        return grantedAuthorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    public String getName() {
        String name = "";
        if (nonNull(getLastName())) {
            name = getLastName();
        }
        if (nonNull(getFirstName())) {
            name = name + " " + getFirstName();
        }
        return name;
    }

    public static User fromCommand(CreateUserCommand createDto) {
        return User.builder()
                .email(createDto.getEmail())
                .firstName(createDto.getFirstName())
                .lastName(createDto.getLastName())
                .username(createDto.getUsername().trim())
                .enabled(true)
                .verified(true)
                .build();
    }

    public static User fromCommand(final CreateClientUserRequest request) {
        return User.builder()
                .email(request.getEmail())
                .firstName(request.getName())
                .lastName(request.getLastName())
                .username(request.getUsername().trim())
                .passwordGenerated(request.isPasswordGenerated())
                .serviceProviderId(request.getServiceProviderId())
                .enabled(true)
                .verified(true)
                .build();
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", email='" + email + '\'' +
                ", enabled=" + enabled +
                ", verified=" + verified +
                ", accountNonLocked=" + accountNonLocked +
                '}';
    }
}
