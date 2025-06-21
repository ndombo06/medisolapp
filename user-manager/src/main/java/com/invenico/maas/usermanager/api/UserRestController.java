package com.invenico.maas.usermanager.api;


import static java.util.Objects.isNull;

import com.invenico.maas.commons.exceptions.AccessDeniedException;
import com.invenico.maas.usermanager.dto.AssignPermissionsCommand;
import com.invenico.maas.usermanager.dto.CreateClientUserRequest;
import com.invenico.maas.usermanager.dto.NewUserCommand;
import com.invenico.maas.usermanager.dto.VerifyUserRequest;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.UserService;
import java.security.Principal;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
public class UserRestController {

    private final UserService userService;

    @PostMapping
    public User createUser(@RequestBody NewUserCommand request) {
        return userService.create(request);
    }

    @PostMapping("/service-provider/{serviceProviderId}")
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
    @PreAuthorize("hasAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).UPDATE_USER)")
    public User updateUser(@PathVariable Long userId, @RequestBody NewUserCommand request) {
        request.setUserId(userId);
        return userService.update(request);
    }

    @DeleteMapping("/{userId}")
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
    @PreAuthorize("hasAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).ENABLE_USER)")
    public User enableUser(@RequestParam boolean enable, @PathVariable Long userId) {
        return userService.enableUser(userId, enable);
    }

    @PatchMapping("/{userId}/assign-permissions")
    public User assignPermissions(@PathVariable Long userId,
                                  @RequestBody AssignPermissionsCommand assignPermissionsCommand) {
        assignPermissionsCommand.setUserId(userId);
        return userService.assignPermissions(assignPermissionsCommand);
    }

    @PatchMapping("/{userId}/un-assign-permissions")
    public User unAssignPermissions(@PathVariable Long userId,
                                    @RequestBody AssignPermissionsCommand assignPermissionsCommand) {
        assignPermissionsCommand.setUserId(userId);
        return userService.unAssignPermissions(assignPermissionsCommand);
    }

    @PostMapping("/verify")
    public User verifyUser(@RequestBody VerifyUserRequest request) {
        return userService.verifyUser(request);
    }


    @PutMapping("/users/reset-password/admin/{userId}")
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
}
