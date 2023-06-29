package com.invenico.maas.usermanager.service;

import com.invenico.maas.commons.PasswordGenerator;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.usermanager.model.Token;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static java.util.Objects.nonNull;

@Component
@RequiredArgsConstructor
public class TokenService {

    private final TokenRepository tokenRepository;

    public Token getTokenByUser(User user) {
        val token = tokenRepository.findByUser(user)
                .orElse(null);

        if (nonNull(token)) {
            if (!token.isExpired()) {
                return token;
            } else {
                token.setToken(generateTokenValue());
                token.setExpiryDate(LocalDateTime.now().plusHours(6));
                return tokenRepository.save(token);
            }
        }

        return createToken(user);
    }

    public Token findTokenByValue(String value) {
        return tokenRepository.findByToken(value)
                .orElseThrow(() -> new RecordNotFoundException("Token record was not found"));
    }

    public void expireToken(String value) {
        val token = findTokenByValue(value);
        token.setExpiryDate(LocalDateTime.now());
        tokenRepository.save(token);
    }

    private Token createToken(User user) {
        val token = Token.builder()
                .token(generateTokenValue())
                .expiryDate(LocalDateTime.now().plusHours(6))
                .user(user)
                .build();

        return tokenRepository.save(token);
    }

    private String generateTokenValue() {
        String tokenValue = PasswordGenerator.generatePassword(8);

        while (tokenRepository.existsByToken(tokenValue)) {
            tokenValue = PasswordGenerator.generatePassword(8);
        }

        return tokenValue;
    }

    public void save(Token token) {
        tokenRepository.save(token);
    }

    public Token findByUserId(Long id) {
        return tokenRepository.findByUserId(id);
    }

    public void delete(Token token) {
        tokenRepository.delete(token);
    }
}
