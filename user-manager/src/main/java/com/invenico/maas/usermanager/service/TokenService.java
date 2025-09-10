package com.invenico.maas.usermanager.service;

import com.invenico.maas.commons.PasswordGenerator;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.usermanager.model.Token;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static java.util.Objects.nonNull;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenService {

    private final TokenRepository tokenRepository;

    public Token getTokenByUser(User user, int length) {

        val token = tokenRepository.findLastToken(user.getId())
                .orElse(null);

        if (nonNull(token)) {
            token.setUsed(false);
            token.setToken(generateTokenValue(length));
            token.setExpiryDate(LocalDateTime.now().plusHours(6));
            return tokenRepository.save(token);
        }

        return createToken(user, length);
    }

    public Token findTokenByValue(String value) {
        return tokenRepository.findByToken(value)
                .orElseThrow(() -> new RecordNotFoundException("Token record was not found"));
    }

    private Token createToken(User user, int length) {
        val token = Token.builder()
                .token(generateTokenValue(length))
                .expiryDate(LocalDateTime.now().plusHours(6))
                .user(user)
                .build();

        return tokenRepository.save(token);
    }

    private String generateTokenValue(final int length) {
        String tokenValue = PasswordGenerator.generatePassword(length);
/*
        while (tokenRepository.existsByToken(tokenValue)) {
            tokenValue = PasswordGenerator.generatePassword(length);
        }
*/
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

    public Token findTokenByValueAndUserId(String otp, long userId) {
        return tokenRepository.findByTokenAndUserId(otp, userId);
    }
}
