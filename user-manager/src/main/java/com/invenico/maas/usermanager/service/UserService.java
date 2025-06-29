package com.invenico.maas.usermanager.service;

import com.invenico.maas.usermanager.dto.AssignPermissionsCommand;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;
import com.invenico.maas.usermanager.dto.ForgotPasswordCommand;
import com.invenico.maas.usermanager.dto.NewUserCommand;
import com.invenico.maas.usermanager.dto.ResetPasswordCommand;
import com.invenico.maas.usermanager.dto.UpdatePasswordCommand;
import com.invenico.maas.usermanager.dto.VerifyUserRequest;
import com.invenico.maas.usermanager.model.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface UserService extends BaseService<User, NewUserCommand, NewUserCommand> {

    Page<User> findByGroup(Long groupId, Integer page, Integer size);

    User enableUser(Long userId, boolean enable);

    User verifyUser(VerifyUserRequest request);

    User findByUsername(String name);

    User assignPermissions(AssignPermissionsCommand assignPermissionsCommand);

    User unAssignPermissions(AssignPermissionsCommand assignPermissionsCommand);

    User findByUsernameForAudit(String username);

    User resetPassword(long userId);

    User save(User user);

    User updateMyAccount(NewUserCommand updateUserCommand);

    void forgotPassword(ForgotPasswordCommand forgotPasswordCommand, HttpServletRequest request);

    void resetPassword(ResetPasswordCommand resetPasswordCommand);

    User changePassword(UpdatePasswordCommand updatePasswordCommand);

    User createClientUser(CreateClientUserRequest command);

    User createVendorUser(CreateClientUserRequest createClientUserRequest);

    boolean existsByUsername(String username);

    User createServiceProviderUser(CreateClientUserRequest request);

    Page<User> findServiceProviderUsers(PageRequest pageRequest);
}
