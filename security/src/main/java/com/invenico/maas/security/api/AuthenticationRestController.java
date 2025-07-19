package com.invenico.maas.security.api;

import static com.invenico.maas.usermanager.model.SystemGroups.MEMBER;
import static com.invenico.maas.usermanager.model.SystemGroups.SERVICE_PROVIDER;
import static com.invenico.maas.usermanager.model.SystemGroups.VENDOR;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.exceptions.AccessDeniedException;
import com.invenico.maas.security.jwt.AuthenticationRequest;
import com.invenico.maas.security.jwt.AuthenticationResponse;
import com.invenico.maas.security.jwt.JwtTokenService;
import com.invenico.maas.security.jwt.JwtUserDetailsService;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationRestController {

    private final JwtUserDetailsService jwtUserDetailsService;

    private final JwtTokenService jwtTokenService;

    private final AuthenticationManager authenticationManager;

    @PostMapping("/authenticate")
    @Audit(resource = "Authentication", action = "User Login", actionType = ActionType.UPDATE)
    public AuthenticationResponse authenticate(@RequestBody @Valid final AuthenticationRequest authenticationRequest) {

        try {
            final User userDetails = (User) jwtUserDetailsService.loadUserByUsername(authenticationRequest.getLogin());

            if (SERVICE_PROVIDER.name().equals(userDetails.getGroup().getName())) {
                throw new AccessDeniedException("Access is denied");
            }

            authenticate(authenticationRequest.getLogin(), authenticationRequest.getPassword());

            return AuthenticationResponse.builder()
                    .serviceProviderId(userDetails.getServiceProviderId())
                    .group(userDetails.getGroup())
                    .email(userDetails.getEmail())
                    .accessToken(jwtTokenService.generateToken(userDetails))
                    .enabled(userDetails.isEnabled())
                    .lastName(userDetails.getLastName())
                    .firstName(userDetails.getFirstName())
                    .username(userDetails.getUsername())
                    .build();
        } catch (Exception ex) {
            throw new AccessDeniedException("Invalid username or password");
        }
    }

    @PostMapping("/authenticate/service-providers")
    @Audit(resource = "Authentication", action = "User Login", actionType = ActionType.UPDATE)
    public AuthenticationResponse serviceProviderAuthenticate(@RequestBody @Valid final AuthenticationRequest authenticationRequest) {

        try {
            final User userDetails = (User) jwtUserDetailsService.loadUserByUsername(authenticationRequest.getLogin());

            if (!SERVICE_PROVIDER.name().equals(userDetails.getGroup().getName())) {
                throw new AccessDeniedException("Access is denied");
            }

            authenticate(authenticationRequest.getLogin(), authenticationRequest.getPassword());

            return AuthenticationResponse.builder()
                    .serviceProviderId(userDetails.getServiceProviderId())
                    .group(userDetails.getGroup())
                    .email(userDetails.getEmail())
                    .accessToken(jwtTokenService.generateToken(userDetails))
                    .enabled(userDetails.isEnabled())
                    .lastName(userDetails.getLastName())
                    .firstName(userDetails.getFirstName())
                    .username(userDetails.getUsername())
                    .build();
        } catch (Exception ex) {
            throw new AccessDeniedException("Invalid username or password");
        }

    }

    @PostMapping("/authenticate/member")
    @Audit(resource = "Authentication", action = "Member Login", actionType = ActionType.UPDATE)
    public AuthenticationResponse memberAuthenticate(@RequestBody @Valid final AuthenticationRequest authenticationRequest) {

        try {
            final User userDetails = (User) jwtUserDetailsService.loadUserByUsername(authenticationRequest.getLogin());

            if (!List.of(MEMBER.name(), VENDOR.name()).contains(userDetails.getGroup().getName()))
                throw new AccessDeniedException("Access is denied");

//            if (!MEMBER.name().equals(userDetails.getGroup().getName()) || (!VENDOR.name().equals(userDetails.getGroup().getName()))) {
//                throw new AccessDeniedException("Access is denied");
//            }

            authenticate(authenticationRequest.getLogin(), authenticationRequest.getPassword());

            return AuthenticationResponse.builder()
                    .serviceProviderId(userDetails.getServiceProviderId())
                    .group(userDetails.getGroup())
                    .email(userDetails.getEmail())
                    .accessToken(jwtTokenService.generateToken(userDetails))
                    .enabled(userDetails.isEnabled())
                    .lastName(userDetails.getLastName())
                    .firstName(userDetails.getFirstName())
                    .username(userDetails.getUsername())
                    .build();
        } catch (Exception ex) {
            throw new AccessDeniedException("Invalid username or password");
        }

    }


    private void authenticate(String username, String password) throws Exception {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (DisabledException e) {
            throw new Exception("USER_DISABLED", e);
        } catch (BadCredentialsException e) {
            throw new Exception("INVALID_CREDENTIALS", e);
        } catch (LockedException e) {
            throw new Exception("ACCOUNT_LOCKED", e);
        }
    }

}

