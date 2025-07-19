package com.invenico.maas.usermanager.api;


import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.exceptions.AccessDeniedException;
import com.invenico.maas.usermanager.dto.AssignPermissionsCommand;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;
import com.invenico.maas.usermanager.dto.NewUserCommand;
import com.invenico.maas.usermanager.dto.VerifyUserRequest;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Collection;

import static java.util.Objects.isNull;


@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
public class UserRestController {

    private final UserService userService;

    @PostMapping
    @Audit(resource = "User Manager", action = "Create User", actionType = ActionType.CREATE)
    public User createUser(@RequestBody NewUserCommand request) {
        return userService.create(request);
    }

    @PostMapping("/service-provider/{serviceProviderId}")
    @Audit(resource = "User Manager", action = "Create Clinic User", actionType = ActionType.CREATE)
    public User createServiceProviderUser(@PathVariable Long serviceProviderId,
                                          @RequestBody CreateClientUserRequest request) {
        request.setServiceProviderId(serviceProviderId);
        return userService.createServiceProviderUser(request);
    }

    @GetMapping("/{userId}")
    public User getUserById(@PathVariable Long userId) {
        return userService.findById(userId);
    }

    @GetMapping(value = "/{page}/{size}")
    public Page<User> getAllUsers(@PathVariable Integer page, @PathVariable Integer size,
                                  @RequestParam(name = "search", required = false) String search) {
        return userService.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateCreated")), search);
    }

    @GetMapping(value = "/all")
    public Collection<User> getAllUsers() {
        return userService.findAll();
    }

    @PutMapping("/{userId}")
    @Audit(resource = "User Manager", action = "Update User", actionType = ActionType.UPDATE)
    @PreAuthorize("hasAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).UPDATE_USER)")
    public User updateUser(@PathVariable Long userId, @RequestBody NewUserCommand request) {
        request.setUserId(userId);
        return userService.update(request);
    }

    @DeleteMapping("/{userId}")
    @Audit(resource = "User Manager", action = "Delete User", actionType = ActionType.DELETE)
    @PreAuthorize("hasAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).DELETE_USER)")
    public void deleteUser(@PathVariable Long userId) {
        userService.delete(userId);
    }

    @GetMapping(value = "/group/{groupId}", params = {"page", "size"})
    public Page<User> getUserByGroup(@PathVariable Long groupId, @RequestParam("page") Integer page,
                                     @RequestParam("size") Integer size) {
        return userService.findByGroup(groupId, page, size);
    }

    @PatchMapping("/{userId}")
    @Audit(resource = "User Manager", action = "Enable User", actionType = ActionType.UPDATE)
    @PreAuthorize("hasAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).ENABLE_USER)")
    public User enableUser(@RequestParam boolean enable, @PathVariable Long userId) {
        return userService.enableUser(userId, enable);
    }

    @PatchMapping("/{userId}/assign-permissions")
    @Audit(resource = "User Manager", action = "Assign User Permissions", actionType = ActionType.UPDATE)
    public User assignPermissions(@PathVariable Long userId,
                                  @RequestBody AssignPermissionsCommand assignPermissionsCommand) {
        assignPermissionsCommand.setUserId(userId);
        return userService.assignPermissions(assignPermissionsCommand);
    }

    @PatchMapping("/{userId}/un-assign-permissions")
    @Audit(resource = "User Manager", action = "UnAssign User Permissions", actionType = ActionType.UPDATE)
    public User unAssignPermissions(@PathVariable Long userId,
                                    @RequestBody AssignPermissionsCommand assignPermissionsCommand) {
        assignPermissionsCommand.setUserId(userId);
        return userService.unAssignPermissions(assignPermissionsCommand);
    }

    @Deprecated(forRemoval = true)
    @PostMapping("/verify")
    @Audit(resource = "User Manager", action = "Verify User Account", actionType = ActionType.UPDATE)
    public User verifyUser(@RequestBody VerifyUserRequest request) {
        return userService.verifyUser(request);
    }

    @PutMapping("/users/reset-password/admin/{userId}")
    @Audit(resource = "User Manager", action = "Admin Reset Password", actionType = ActionType.UPDATE)
    public User resetUserPassword(@PathVariable long userId) {
        return userService.resetPassword(userId);
    }

    @GetMapping("/profile")
    public User getProfile(Principal principal) {
        if(isNull(principal)){
            throw new AccessDeniedException("You need to be logged in to perform this action");
        }
        return userService.findByUsername(principal.getName());
    }

    @GetMapping("/{page}/{size}/service-provider")
    public Page<User> getServiceProviderUsers(@PathVariable int page, @PathVariable int size) {
        return userService.findServiceProviderUsers(PageRequest.of(page, size));
    }
}
