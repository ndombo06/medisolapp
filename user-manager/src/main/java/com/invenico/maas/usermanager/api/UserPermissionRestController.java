package com.invenico.maas.usermanager.api;


import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.usermanager.dto.AssignUserPermissionRequest;
import com.invenico.maas.usermanager.dto.UserPermissionResponse;
import com.invenico.maas.usermanager.model.UserPermission;
import com.invenico.maas.usermanager.service.UserPermissionService;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public Collection<UserPermissionResponse> getAllPermissions() {
        return userPermissionService.findAll();
    }

    @GetMapping("/{id}")
    public UserPermission getUserPermission(@PathVariable Long id) {
        return userPermissionService.findById(id);
    }

    @GetMapping("/un-assigned/{groupId}")
    public Collection<UserPermissionResponse> getAllUnAssignedPermissions(@PathVariable Long groupId) {
        return userPermissionService.findAllUnAssignedPermissions(groupId);
    }

    @GetMapping("/assigned/{groupId}")
    public Collection<UserPermissionResponse> getAllAssignedPermissions(@PathVariable Long groupId) {
        return userPermissionService.findAllAssignedPermissions(groupId);
    }

    @PostMapping("/assign-permissions")
    @Audit(resource = "User Manager", action = "Assign Group Permissions", actionType = ActionType.UPDATE)
    @PreAuthorize("hasAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).ASSIGN_GROUP_PERMISSION)")
    public Collection<UserPermissionResponse> assignPermissions(@RequestBody AssignUserPermissionRequest request) {
        return userPermissionService.assignPermissions(request);
    }

    @PostMapping("/un-assign-permissions")
    @Audit(resource = "User Manager", action = "UnAssign Group Permissions", actionType = ActionType.UPDATE)
    @PreAuthorize("hasAuthority(T(com.invenico.maas.usermanager.model.SystemPermissions).UNASSIGN_GROUP_PERMISSION)")
    public Collection<UserPermissionResponse> unAssignPermissions(@RequestBody AssignUserPermissionRequest request) {
        return userPermissionService.unAssignPermissions(request);
    }

}
