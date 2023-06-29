package com.invenico.maas.usermanager.service;

import com.invenico.maas.usermanager.dto.AssignUserPermissionRequest;
import com.invenico.maas.usermanager.dto.CreatePermissionsRequest;
import com.invenico.maas.usermanager.model.UserPermission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;

public interface UserPermissionService {

    Page<UserPermission> findAll(Pageable pageable);

    Collection<UserPermission> findAll();

    UserPermission findById(Long id);
    UserPermission findByAuthority(String authority);

    Collection<UserPermission> findAllUnAssignedPermissions(Long id);

    Collection<UserPermission> findAllAssignedPermissions(Long groupId);

    List<UserPermission> createUserPermission(CreatePermissionsRequest request);

    Collection<UserPermission> assignPermissions(AssignUserPermissionRequest request);

    Collection<UserPermission> unAssignPermissions(AssignUserPermissionRequest request);
}
