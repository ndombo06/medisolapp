package com.invenico.maas.security.jwt;


import com.invenico.maas.usermanager.dto.response.GroupResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationResponse {

    private String accessToken;

    private String username;

    private Long serviceProviderId;

    private String firstName;

    private String lastName;

    private String email;

    private GroupResponse group;

    private boolean forcePasswordChange;

}
