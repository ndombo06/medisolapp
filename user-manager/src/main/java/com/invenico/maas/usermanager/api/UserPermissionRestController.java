package com.invenico.maas.usermanager.api;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.invenico.maas.usermanager.dto.AssignUserPermissionRequest;
import com.invenico.maas.usermanager.model.UserPermission;
import com.invenico.maas.usermanager.service.UserPermissionService;

import java.util.Collection;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/user-permission")
public class UserPermissionRestController {

    private final UserPermissionService userPermissionService;

    @GetMapping(value = "/", params = {"page", "size"})
    public Page<UserPermission> getAllPermissions(@PageableDefault(sort = {"authority"}, direction = Sort.Direction.ASC) Pageable pageable) {
        return userPermissionService.findAll(pageable);
    }

    @GetMapping("/all")
    public Collection<UserPermission> getAllPermissions() {
        return userPermissionService.findAll();
    }

    @GetMapping("/{id}")
    public UserPermission getUserPermission(@PathVariable Long id) {
        return userPermissionService.findById(id);
    }

    @GetMapping("/un-assigned/{groupId}")
    public Collection<UserPermission> getAllUnAssignedPermissions(@PathVariable Long groupId) {
        return userPermissionService.findAllUnAssignedPermissions(groupId);
    }

    @GetMapping("/assigned/{groupId}")
    public Collection<UserPermission> getAllAssignedPermissions(@PathVariable Long groupId) {
        return userPermissionService.findAllAssignedPermissions(groupId);
    }

    @PostMapping("/assign-permissions")
    @PreAuthorize("hasAuthority(T(zw.co.jugaad.envirogas.usermanager.permissions.context.SystemPermissions).ASSIGN_GROUP_PERMISSION)")
    public Collection<UserPermission> assignPermissions(@RequestBody AssignUserPermissionRequest request) {
        return userPermissionService.assignPermissions(request);
    }

    @PostMapping("/un-assign-permissions")
    @PreAuthorize("hasAuthority(T(zw.co.jugaad.envirogas.usermanager.permissions.context.SystemPermissions).UNASSIGN_GROUP_PERMISSION)")
    public Collection<UserPermission> unAssignPermissions(@RequestBody AssignUserPermissionRequest request) {
        return userPermissionService.unAssignPermissions(request);
    }

}
