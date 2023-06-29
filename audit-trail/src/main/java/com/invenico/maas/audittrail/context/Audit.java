package com.invenico.maas.audittrail.context;

import lombok.*;
import org.hibernate.Hibernate;
import org.hibernate.annotations.CreationTimestamp;

import  jakarta.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "audit")
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    @Temporal(TemporalType.TIMESTAMP)
    @CreationTimestamp
    private Date dateCreated;

    @Column
    private String performedBy;

    @Column
    private String actionType;

    @Lob
    private String resource;

    @Lob
    private String actionPerformed;

    @Lob
    private String arguments;

    @Lob
    private String returnedData;

    private String sourceIP;

    private String host;

    private String remoteUser;

    private String country;

    private String timeZone;

    private String userAgent;

    private String operatingSystem;

    private String browser;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Audit that = (Audit) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
