package com.invenico.maas.usermanager.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "access_token",
        indexes = {
                @Index(name = "idx_access_token_id", columnList = "id"),
                @Index(name = "idx_access_token_username", columnList = "username")
        }
)
public class AccessToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String token;

    private LocalDateTime createdAt = LocalDateTime.now();
}
