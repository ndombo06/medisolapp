package com.invenico.maas.usermanager.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Date;

public interface UserResponse {

    long getId();

    String getFirstName();

    String getLastName();

    String getUsername();

    String getEmail();

    boolean isEnabled();

    boolean isVerified();

    boolean isAccountNonLocked();

    Long getServiceProviderId();

    Long getMemberId();

    String getName();

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm", locale = "en_ZW", timezone = "Africa/Harare")
    Date getDateCreated();

    @JsonIgnore
    Long getGroupId();

    @JsonIgnore
    String getGroupName();

    @JsonIgnore
    String getGroupDescription();

    default GroupResponse getGroup() {
       return new GroupResponse(getGroupId(), getGroupName(), getGroupDescription());
    }
}

