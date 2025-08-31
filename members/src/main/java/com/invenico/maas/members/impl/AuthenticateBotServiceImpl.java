package com.invenico.maas.members.impl;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.commons.exceptions.AccessDeniedException;
import com.invenico.maas.members.service.AuthenticateBotService;
import com.invenico.maas.notifications.smses.SmsService;
import com.invenico.maas.security.jwt.AuthenticateBotRequest;
import com.invenico.maas.security.jwt.AuthenticationResponse;
import com.invenico.maas.security.jwt.AuthenticationService;
import com.invenico.maas.security.jwt.VerifyBotOTPRequest;
import com.invenico.maas.notifications.smses.clickatell.ClickatelFeignClient;
import com.invenico.maas.usermanager.model.Token;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.repository.UserRepository;
import com.invenico.maas.usermanager.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static com.invenico.maas.commons.BeanValidator.validate;

@Service
@RequiredArgsConstructor
public class AuthenticateBotServiceImpl implements AuthenticateBotService {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final ClickatelFeignClient clickatelFeignClient;
    private final AuthenticationService authenticationService;
    private final SmsService smsService;

    private static final Duration OTP_REQUEST_COOLDOWN = Duration.ofMinutes(1);

    @Override
    public GenericResponse authenticateBotMember(final AuthenticateBotRequest request) {
        validate(request);

        final User user = userRepository.findByMobileNumber(request.getMobileNumber())
                .orElseThrow(() -> new AccessDeniedException("Invalid login attempt"));

        final Token token = tokenService.getTokenByUser(user, 4);

        final LocalDateTime createdAt = token.getDateCreated()
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        final LocalDateTime cooldownTime = createdAt.plus(OTP_REQUEST_COOLDOWN);

        if (LocalDateTime.now().isBefore(cooldownTime)) {
            throw new AccessDeniedException("OTP was recently sent. Please wait before requesting again.");
        }

        final String message = String.format(
                "Welcome to CHEF. Your one-time password (OTP) is: %s. Please do not share this OTP with anyone. " +
                        "If you suspect suspicious activity, contact our support center.",
                token.getToken()
        );

        smsService.send(request.getMobileNumber(), message);

        return new GenericResponse("OTP successfully sent");
    }

    @Override
    public AuthenticationResponse verifyOTP(final VerifyBotOTPRequest request) {
        validate(request);

        final Token token = tokenService.findTokenByValue(request.getOtp());

        if (token.isExpired()) {
            throw new AccessDeniedException("OTP has expired");
        }

        if (token.isUsed()) {
            throw new AccessDeniedException("OTP has already been used");
        }

        token.setUsed(true);
        tokenService.save(token);

        return authenticationService.generateAccessToken(token.getUser());
    }
}
