package com.invenico.maas.usermanager.service.impl;

import com.invenico.maas.commons.PasswordGenerator;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordExistsException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.usermanager.dto.*;
import com.invenico.maas.usermanager.dto.response.UserResponse;
import com.invenico.maas.usermanager.events.*;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.model.UserPermission;
import com.invenico.maas.usermanager.repository.GroupRepository;
import com.invenico.maas.usermanager.repository.UserRepository;
import com.invenico.maas.usermanager.service.GroupService;
import com.invenico.maas.usermanager.service.TokenService;
import com.invenico.maas.usermanager.service.UserPermissionService;
import com.invenico.maas.usermanager.service.UserService;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

import static com.invenico.maas.commons.BeanValidator.validate;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@Slf4j
@Service
public class UserServiceImpl extends BaseServiceImpl<User, NewUserCommand, NewUserCommand> implements UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final GroupRepository groupRepository;

    private final UserPermissionService userPermissionService;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final TokenService tokenService;

    private final GroupService groupService;

    private final AuthenticatedUserUtil authenticatedUserUtil;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           GroupRepository groupRepository,
                           ApplicationEventPublisher applicationEventPublisher, TokenService tokenService,
                           UserPermissionService userPermissionService, GroupService groupService,
                           AuthenticatedUserUtil authenticatedUserUtil) {
        super(userRepository);
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.groupRepository = groupRepository;
        this.userPermissionService = userPermissionService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.tokenService = tokenService;
        this.groupService = groupService;
        this.authenticatedUserUtil = authenticatedUserUtil;
    }


    @Override
    public User create(NewUserCommand request) {
        log.info("---> Create user with group id {}", request.getGroupId());
        validate(request);

        val user = buildUser(request);

        userRepository.findByUsername(user.getUsername()).ifPresent(user1 -> {
            throw new RecordExistsException("Username " + user.getUsername() + " is available,please choose " + "another");
        });
        userRepository.findByEmail(user.getEmail()).ifPresent(user1 -> {
            throw new RecordExistsException("Email " + user.getEmail() + " is available,please choose " + "another");
        });
        val group = groupRepository.findById(request.getGroupId()).orElseThrow(() -> new RecordNotFoundException("Group with id :" + request.getGroupId() + " not found"));

        user.setGroup(group);

        String password = user.getPassword();

        user.setPassword(passwordEncoder.encode(password));
        user.setPasswordGenerated(true);

        val registeredUser = userRepository.save(user);

        applicationEventPublisher.publishEvent(new OnUserCreateEvent(this, registeredUser, password));

        return registeredUser;
    }

    @Override
    public User findById(Long userId) {

        log.info("Fetching user with id {}", userId);

        return userRepository.findById(userId).orElseThrow(() -> new RecordNotFoundException("User with id " + userId + " not found"));
    }

    @Override
    public User update(NewUserCommand request) {
        log.info("---> Update user with id {}", request.getUserId());
        validate(request);

        val user = findById(request.getUserId());

        val group = groupRepository.findById(request.getGroupId()).orElseThrow(() -> new RecordNotFoundException("Group with id :" + request.getGroupId() + "not found"));

        user.setGroup(group);
        user.setEmail(request.getEmail());
        user.setUsername(request.getUsername());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        return userRepository.save(user);
    }


    @Override
    public Page<User> findByGroup(Long groupId, Integer page, Integer size) {

        val group = groupRepository.findById(groupId).orElseThrow(() -> new RecordNotFoundException("Group with id :" + groupId + " not found"));

        Page<User> users = userRepository.findByGroup(group, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateCreated")));

        if (users.getTotalElements() == 0) {
            throw new RecordNotFoundException("No users found.");
        }
        log.info("-----> Users {}", users.getContent());
        return users;
    }

    @Override
    public User enableUser(Long userId, boolean enable) {

        log.info("---> Enable user with id {}", userId);
        if (isNull(userId)) {
            throw new InvalidRequestException("User id is required");
        }
        val user = findById(userId);

        user.setEnabled(enable);

        return userRepository.save(user);
    }

    @Override
    public User verifyUser(VerifyUserRequest request) {
        log.info("---> Enable user with token {}", request.getToken());
        validate(request);

        val token = request.getToken();

        val retrievedToken = tokenService.findTokenByValue(token);

        LocalDateTime dateTime = LocalDateTime.now();
        if (retrievedToken.getExpiryDate().isBefore(dateTime) || retrievedToken.isUsed()) {
            throw new InvalidRequestException("Verification token expired");
        }

        val user = retrievedToken.getUser();

        retrievedToken.setUsed(false);
        tokenService.save(retrievedToken);

        user.setVerified(true);
        user.setEnabled(true);

        return userRepository.save(user);
    }

    @Override
    public User findByUsername(String name) {
        return userRepository.findByUsername(name)
                .orElseThrow(() -> new RecordNotFoundException("User not found"));
    }

    @Override
    public User findByUsernameForAudit(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    @Override
    public User resetPassword(long userId) {
        val user = findById(userId);

        val rawPassword = PasswordGenerator.generatePassword(8);
        val password = passwordEncoder.encode(rawPassword);

        user.setPassword(password);

        val persistedUser = userRepository.save(user);

        val passwordResetEvent = new PasswordResetEvent(this, persistedUser, rawPassword);

        applicationEventPublisher.publishEvent(passwordResetEvent);

        return persistedUser;
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public User updateMyAccount(NewUserCommand updateUserCommand) {
        return update(updateUserCommand);
    }

    @Override
    public Collection<User> findAll() {
        return userRepository.findAll();
    }

    private User buildUser(NewUserCommand request) {

        val password = PasswordGenerator.generatePassword(5);

        return User.builder().password(password)
                .username(request.getUsername())
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .enabled(true)
                .build();
    }

    @Override
    public void delete(Long id) {
        val token = tokenService.findByUserId(id);

        if (nonNull(token))
            tokenService.delete(token);

        super.delete(id);
    }

    @Override
    public void forgotPassword(ForgotPasswordCommand forgotPasswordCommand, HttpServletRequest request) {
        val user = userRepository.findByUsername(forgotPasswordCommand.getUsername()).orElseGet(() -> userRepository.findByEmail(forgotPasswordCommand.getUsername()).orElseThrow(() -> new RecordNotFoundException("You don't have an existing account. To access the system, please register for an account.")));

        val origin = request.getHeader(HttpHeaders.ORIGIN);
        log.debug("### Request origin :{}", origin);

        val token = tokenService.getTokenByUser(user, 8);

        val forgotPasswordEvent = new ForgotPasswordEvent(this, token);

        applicationEventPublisher.publishEvent(forgotPasswordEvent);
    }

    @Override
    public void resetPassword(ResetPasswordCommand resetPasswordCommand) {
        validate(resetPasswordCommand);

        if (!resetPasswordCommand.getPassword().equals(resetPasswordCommand.getConfirmPassword())) {
            throw new InvalidRequestException("Password and confirm password do not match");
        }

        val token = tokenService.findTokenByValue(resetPasswordCommand.getToken());

        if (token.isExpired() || token.isUsed()) {
            throw new InvalidRequestException("Token is expired");
        }

        val user = token.getUser();

        val newPassword = passwordEncoder.encode(resetPasswordCommand.getPassword());

        user.setPassword(newPassword);

        token.setExpiryDate(LocalDateTime.now());
        tokenService.save(token);

        val passwordResetEvent = new PasswordResetEvent(this, user, resetPasswordCommand.getPassword());
        applicationEventPublisher.publishEvent(passwordResetEvent);

        userRepository.save(user);
    }

    @Override
    public User updatePassword(UpdatePasswordCommand updatePasswordCommand) {
        final User user = setPassword(updatePasswordCommand);

        return userRepository.save(user);
    }

    @Override
    public User createClientUser(CreateClientUserRequest createClientUserRequest) {
        validate(createClientUserRequest);

        if (userRepository.existsByUsername(createClientUserRequest.getUsername())) {
            throw new InvalidRequestException("Username already in use");
        }

        final var createUserCommand = getCreateUserCommand(createClientUserRequest);

        var user = createUser(createUserCommand);
        user.setPasswordGenerated(createClientUserRequest.isPasswordGenerated());
        user.setServiceProviderId(createClientUserRequest.getServiceProviderId());
        user = userRepository.save(user);

        applicationEventPublisher.publishEvent(new OnAccountCreationEmailEvent(this, user));

        return user;
    }

    @Override
    public User createMemberUser(final CreateClientUserRequest request) {
        validate(request);

        final String username = request.getUsername().trim();
        if (StringUtils.containsWhitespace(username)) {
            throw new InvalidRequestException("Username must not contain any whitespaces");
        }

        if (userRepository.existsByUsername(username)) {
            throw new InvalidRequestException("Username already in use");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new InvalidRequestException("Password do not match");
        }

        User user = User.fromCommand(request);

        final String rawPassword = request.getPassword();

        val encryptedPassword = passwordEncoder.encode(rawPassword);
        user.setPassword(encryptedPassword);
        user.setGroup(request.getGroup());
        user = userRepository.save(user);

        applicationEventPublisher.publishEvent(new OnAccountCreationSmsEvent(
                this, request.getMobileNumber(), user.getUsername(), rawPassword));

        return user;
    }

    private static CreateUserCommand getCreateUserCommand(CreateClientUserRequest createClientUserRequest) {
        val createUserCommand = new CreateUserCommand();
        createUserCommand.setFirstName(createClientUserRequest.getName());
        createUserCommand.setUsername(createClientUserRequest.getUsername());
        createUserCommand.setEmail(createClientUserRequest.getEmail());
        createUserCommand.setPassword(createClientUserRequest.getPassword());
        createUserCommand.setConfirmPassword(createClientUserRequest.getConfirmPassword());
        createUserCommand.setGroup(createClientUserRequest.getGroup());
        createUserCommand.setLastName(createClientUserRequest.getLastName());
        return createUserCommand;
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public User createServiceProviderUser(CreateClientUserRequest request) {
        validate(request);

        val group = groupService.findByName(SystemGroups.SERVICE_PROVIDER.name());

        val password = PasswordGenerator.generatePassword(8);

        request.setGroup(group);
        request.setPasswordGenerated(true);
        request.setConfirmPassword(password);
        request.setPassword(password);

        return createClientUser(request);
    }

    @Override
    public Page<UserResponse> findServiceProviderUsers(final PageRequest pageRequest) {

        final String username = authenticatedUserUtil.getUsername();

        final Long serviceProviderId = userRepository.findServiceProviderIdByUsername(username);

        return userRepository.findAllByServiceProviderId(serviceProviderId, pageRequest);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public void addUserToGroup(String username, Group vendorGroup) {
        final User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidRequestException("User not found"));
        user.setGroup(vendorGroup);
    }

    public void validateEmail(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new InvalidRequestException("User with the same email already exist");
        }
    }

    private User createUser(CreateUserCommand createDto) {
        validate(createDto);

        if (nonNull(createDto.getEmail())) {
            validateEmail(createDto.getEmail());
        }

        if (StringUtils.containsWhitespace(createDto.getUsername().trim()))
            throw new InvalidRequestException("Username must not contain any whitespaces");

        if (!createDto.getPassword().equals(createDto.getConfirmPassword()))
            throw new InvalidRequestException("Password do not match");

        val user = User.fromCommand(createDto);

        val password = passwordEncoder.encode(createDto.getPassword());
        user.setPassword(password);

        user.setGroup(createDto.getGroup());

        return userRepository.save(user);
    }

    @Override
    public User assignPermissions(AssignPermissionsCommand assignPermissionsCommand) {
        User user = findById(assignPermissionsCommand.getUserId());

        Set<UserPermission> permissions = assignPermissionsCommand.getPermissions()
                .stream()
                .map(userPermissionService::findByAuthority)
                .collect(Collectors.toSet());

        return userRepository.save(user);
    }

    @Override
    public User unAssignPermissions(AssignPermissionsCommand assignPermissionsCommand) {
        User user = findById(assignPermissionsCommand.getUserId());

        Set<UserPermission> permissions = assignPermissionsCommand.getPermissions()
                .stream()
                .map(userPermissionService::findByAuthority)
                .collect(Collectors.toSet());

        return userRepository.save(user);
    }

    @Override
    public Page<UserResponse> findAll(Pageable pageable) {
        return userRepository.findAllUsers(pageable);
    }

    @Override
    public User changePassword(UpdatePasswordCommand updatePasswordCommand) {

        final User user = setPassword(updatePasswordCommand);

        user.setEnforcePasswordChange(false);

        return userRepository.save(user);
    }

    private User setPassword(UpdatePasswordCommand updatePasswordCommand) {
        validate(updatePasswordCommand);

        if (!updatePasswordCommand.getPassword().equals(updatePasswordCommand.getConfirmPassword())) {
            throw new InvalidRequestException("Password and confirm password do not match");
        }

        val oldPassword = updatePasswordCommand.getOldPassword();
        val password = updatePasswordCommand.getPassword();

        val user = findByUsername(updatePasswordCommand.getUsername());

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new InvalidRequestException("Invalid old password");
        }

        val newPassword = passwordEncoder.encode(password);

        user.setPassword(newPassword);

        return user;
    }
}
