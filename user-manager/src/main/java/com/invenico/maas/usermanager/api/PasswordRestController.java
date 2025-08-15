package com.invenico.maas.usermanager.api;


import static java.util.Objects.isNull;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.exceptions.AccessDeniedException;
import com.invenico.maas.usermanager.dto.ForgotPasswordCommand;
import com.invenico.maas.usermanager.dto.ResetPasswordCommand;
import com.invenico.maas.usermanager.dto.UpdatePasswordCommand;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1")
public class PasswordRestController {

    private final UserService userService;

    @PostMapping("/users/forgot-password")
    @Audit(resource = "User Manager", action = "Forgot Password", actionType = ActionType.UPDATE)
    public void forgotPassword(@RequestBody ForgotPasswordCommand forgotPasswordCommand, HttpServletRequest request) {
        userService.forgotPassword(forgotPasswordCommand, request);
    }

    @PostMapping("/users/reset-password")
    @Audit(resource = "User Manager", action = "Reset Password", actionType = ActionType.UPDATE)
    public void resetPassword(@RequestBody ResetPasswordCommand resetPasswordCommand) {
        userService.resetPassword(resetPasswordCommand);
    }

    @PostMapping("/users/update-password")
    @Audit(resource = "User Manager", action = "Update Password", actionType = ActionType.UPDATE)
    public User updatePassword(@RequestBody UpdatePasswordCommand updatePasswordContext, Principal principal) {
        if (isNull(principal)) {
            throw new AccessDeniedException("Unauthorized.");
        }
        updatePasswordContext.setUsername(principal.getName());
        return userService.updatePassword(updatePasswordContext);
    }

    @PostMapping("/users/change-password")
    @Audit(resource = "User Manager", action = "Change Password", actionType = ActionType.UPDATE)
    public User changePassword(@RequestBody UpdatePasswordCommand updatePasswordContext, Principal principal) {
        if (isNull(principal)) {
            throw new AccessDeniedException("Unauthorized.");
        }
        updatePasswordContext.setUsername(principal.getName());
        return userService.changePassword(updatePasswordContext);
    }
}
