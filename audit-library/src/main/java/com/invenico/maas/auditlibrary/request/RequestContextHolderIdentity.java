package com.invenico.maas.auditlibrary.request;

public interface RequestContextHolderIdentity {

    String getUsername();

    String getRemoteIp();

    String getRemoteHost();

    String getRemoteUser();

    String getCountry();

    String getTimeZone();

    String getUserAgent();

    String getOperatingSystem();

    String getBrowser();

    String getSession();
}
