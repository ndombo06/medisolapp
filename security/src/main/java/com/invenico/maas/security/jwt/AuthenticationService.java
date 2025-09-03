package com.invenico.maas.security.jwt;

import com.invenico.maas.commons.exceptions.AccessDeniedException;
import com.invenico.maas.usermanager.dto.response.GroupResponse;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.checkerframework.checker.i18n.qual.LocalizableKey;
import org.springframework.security.authentication.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final JwtUserDetailsService jwtUserDetailsService;
    private final JwtTokenService jwtTokenService;
    private final AuthenticationManager authenticationManager;
    private final AccessTokenService accessTokenService;

    public AuthenticationResponse authenticateUser(final AuthenticationRequest request, final List<String> allowedGroups) {
        try {
            final User user = (User) jwtUserDetailsService.loadUserByUsername(request.getLogin());

            if (!allowedGroups.contains(user.getGroup().getName())) {
                throw new AccessDeniedException("Access is denied");
            }

            authenticate(request.getLogin(), request.getPassword());

            return generateAccessToken(user);

        } catch (Exception e) {
            e.printStackTrace();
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

    public AuthenticationResponse generateAccessToken(final User user) {
        final String token = jwtTokenService.generateToken(user);
        accessTokenService.storeToken(user.getUsername(), token);

        final Group group = user.getGroup();

        return AuthenticationResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .group(new GroupResponse(group.getId(), group.getName(), group.getDescription()))
                .serviceProviderId(user.getServiceProviderId())
                .accessToken(token)
                .forcePasswordChange(user.isPasswordGenerated())
                .build();
    }
}
