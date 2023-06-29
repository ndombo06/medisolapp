package com.invenico.maas.usermanager.api;


import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.invenico.maas.commons.exceptions.AccessDeniedException;
import com.invenico.maas.usermanager.dto.ForgotPasswordCommand;
import com.invenico.maas.usermanager.dto.ResetPasswordCommand;
import com.invenico.maas.usermanager.dto.UpdatePasswordCommand;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.UserService;

import java.security.Principal;

import static java.util.Objects.isNull;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1")
public class PasswordRestController {

    private final UserService userService;

    @PostMapping("/users/forgot-password")
    public void forgotPassword(@RequestBody ForgotPasswordCommand forgotPasswordCommand, HttpServletRequest request) {
        userService.forgotPassword(forgotPasswordCommand, request);
    }

    @PostMapping("/users/reset-password")
    public void resetPassword(@RequestBody ResetPasswordCommand resetPasswordCommand) {
        userService.resetPassword(resetPasswordCommand);
    }

    @PostMapping("/users/update-password")
    public User changePassword(@RequestBody UpdatePasswordCommand updatePasswordContext, Principal principal) {
        if (isNull(principal)) {
            throw new AccessDeniedException("You need to be logged in to perform this action.");
        }
        updatePasswordContext.setUsername(principal.getName());
        return userService.changePassword(updatePasswordContext);
    }

}
