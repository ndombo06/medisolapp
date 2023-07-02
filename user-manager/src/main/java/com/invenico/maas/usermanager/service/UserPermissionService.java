package com.invenico.maas.usermanager.service;

import com.invenico.maas.usermanager.dto.AssignUserPermissionRequest;
import com.invenico.maas.usermanager.dto.CreatePermissionsRequest;
import com.invenico.maas.usermanager.dto.UserPermissionResponse;
import com.invenico.maas.usermanager.model.UserPermission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;

public interface UserPermissionService {

    Page<UserPermission> findAll(Pageable pageable);

    Collection<UserPermissionResponse> findAll();

    UserPermission findById(Long id);
    UserPermission findByAuthority(String authority);

    Collection<UserPermissionResponse> findAllUnAssignedPermissions(Long id);

    Collection<UserPermissionResponse> findAllAssignedPermissions(Long groupId);

    List<UserPermission> createUserPermission(CreatePermissionsRequest request);

    Collection<UserPermissionResponse> assignPermissions(AssignUserPermissionRequest request);

    Collection<UserPermissionResponse> unAssignPermissions(AssignUserPermissionRequest request);
}
