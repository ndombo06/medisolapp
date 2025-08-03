package com.invenico.maas.usermanager.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;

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

