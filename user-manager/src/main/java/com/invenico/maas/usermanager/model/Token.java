package com.invenico.maas.usermanager.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.commons.model.BaseEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.Hibernate;

@Getter
@Setter
@ToString
@Entity
@Table(name = "token",
        indexes = {
                @Index(name = "idx_token_id", columnList = "id"),
                @Index(name = "idx_token_token", columnList = "token"),
                @Index(name = "idx_token_user_id", columnList = "user_id"),
                @Index(name = "idx_token_date_created", columnList = "dateCreated desc"),
        })
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class Token extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token;

    @OneToOne
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "FK_token_user"))
    private User user;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", timezone = "Africa/Harare")
    private LocalDateTime expiryDate;

    private boolean expired;

    private boolean used;

    public boolean isExpired() {
        final LocalDateTime dateTime = LocalDateTime.now();
        return this.getExpiryDate().isBefore(dateTime);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Token token = (Token) o;
        return id != null && Objects.equals(id, token.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
