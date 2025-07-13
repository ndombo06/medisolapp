package com.invenico.maas.members.dto.response;

import lombok.Data;

@Data
public class UserSummary {

    private String firstName;

    private String lastName;

    private String username;

    private String email;

    private boolean enabled;
}
