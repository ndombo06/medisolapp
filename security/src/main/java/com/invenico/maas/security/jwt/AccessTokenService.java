package com.invenico.maas.security.jwt;

import com.invenico.maas.usermanager.model.AccessToken;
import com.invenico.maas.usermanager.repository.AccessTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccessTokenService {

    private final AccessTokenRepository accessTokenRepository;

    public void storeToken(final String username, final String token) {
        final Optional<AccessToken> existing = accessTokenRepository.findByUsername(username);
        if (existing.isPresent()) {
            AccessToken accessToken = existing.get();
            accessToken.setToken(token);
            accessToken.setCreatedAt(LocalDateTime.now());
            accessTokenRepository.save(accessToken);
        } else {
            accessTokenRepository.save(new AccessToken(null, username, token, LocalDateTime.now()));
        }
    }

    public boolean isTokenValid(final String username, String token) {
        return accessTokenRepository.findByUsername(username)
                .map(userToken -> userToken.getToken().equals(token))
                .orElse(false);
    }
}
