package com.invenico.maas.auditlibrary.audit;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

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
