package com.invenico.maas.auditlibrary.audit;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateAuditRequest {

    private Date dateCreated;

    private String performedBy;

    private String actionType;

    private String resource;

    private String actionPerformed;

    private String arguments;

    private String returnedData;

    private String sourceIP;

    private String host;

    private String remoteUser;

    private String country;

    private String timeZone;

    private String userAgent;

    private String operatingSystem;

    private String browser;

}
