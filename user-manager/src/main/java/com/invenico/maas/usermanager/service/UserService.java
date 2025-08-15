package com.invenico.maas.usermanager.service;

import com.invenico.maas.usermanager.dto.*;
import com.invenico.maas.usermanager.dto.response.UserResponse;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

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

    User updatePassword(UpdatePasswordCommand updatePasswordCommand);

    User createClientUser(CreateClientUserRequest command);

    User createMemberUser(CreateClientUserRequest createClientUserRequest);

    boolean existsByUsername(String username);

    User createServiceProviderUser(CreateClientUserRequest request);

    Page<UserResponse> findServiceProviderUsers(PageRequest pageRequest);

    boolean existsByEmail(String email);

    void addUserToGroup(String username, Group vendorGroup);

    Page<UserResponse> findAll(Pageable pageable);

    User changePassword(UpdatePasswordCommand updatePasswordContext);
}
