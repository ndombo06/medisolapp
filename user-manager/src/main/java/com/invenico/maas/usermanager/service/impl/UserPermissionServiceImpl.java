package com.invenico.maas.usermanager.service.impl;

import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.usermanager.dto.AssignUserPermissionRequest;
import com.invenico.maas.usermanager.dto.CreatePermissionsRequest;
import com.invenico.maas.usermanager.dto.UserPermissionResponse;
import com.invenico.maas.usermanager.model.SystemPermissions;
import com.invenico.maas.usermanager.model.UserPermission;
import com.invenico.maas.usermanager.repository.GroupRepository;
import com.invenico.maas.usermanager.repository.UserPermissionRepository;
import com.invenico.maas.usermanager.service.UserPermissionService;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static com.invenico.maas.usermanager.dto.UserPermissionResponse.mapToDto;
import static java.util.stream.Collectors.toSet;

@Service
public class UserPermissionServiceImpl implements UserPermissionService {

    private final UserPermissionRepository userPermissionRepository;

    private final GroupRepository groupRepository;

    public UserPermissionServiceImpl(
            UserPermissionRepository userPermissionRepository, GroupRepository groupRepository) {
        this.userPermissionRepository = userPermissionRepository;
        this.groupRepository = groupRepository;
    }

    @Override
    public Page<UserPermission> findAll(Pageable pageable) {
        return userPermissionRepository.findAll(pageable);
    }

    @Override
    public Collection<UserPermissionResponse> findAll() {
        return mapToDto(userPermissionRepository.findAll());
    }

    @Override
    public UserPermission findById(Long id) {
        return userPermissionRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("User permission with id " + id + " not found"));
    }

    @Override
    public UserPermission findByAuthority(String authority) {
        return userPermissionRepository.findByAuthority(authority)
                .orElseThrow(() -> new RecordNotFoundException("User permission with authority: " + authority + " not found"));
    }

    @Override
    public Collection<UserPermissionResponse> findAllUnAssignedPermissions(Long id) {

        val group = groupRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("User group with id " + id + " not found"));

        val allAssignedPermissions = group.getPermissions();

        return mapToDto(userPermissionRepository.findAll()
                .parallelStream()
                .filter(userPermission -> !allAssignedPermissions.contains(userPermission))
                .collect(Collectors.toList()));
    }

    @Override
    public Collection<UserPermissionResponse> findAllAssignedPermissions(Long groupId) {
        val group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RecordNotFoundException("User group with id " + groupId + " not found"));
        return mapToDto(group.getPermissions());
    }

    @Override
    public List<UserPermission> createUserPermission(CreatePermissionsRequest request) {
        val allPermissions = userPermissionRepository.findAll()
                .parallelStream()
                .map(userPermission -> SystemPermissions.valueOf(userPermission.getAuthority()))
                .collect(toSet());

        val newPermissions = request.getPermissions()
                .parallelStream()
                .filter(permission -> !allPermissions.contains(permission))
                .map(UserPermission::create)
                .collect(toSet());

        return userPermissionRepository.saveAll(newPermissions);
    }

    @Override
    public Collection<UserPermissionResponse> assignPermissions(AssignUserPermissionRequest request) {
        val group = groupRepository.findById(request.getRoleId())
                .orElseThrow(() -> new RecordNotFoundException("Role not found"));
        val userPermissions = userPermissionRepository.findAllById(request.getAuthoritiesId());
        group.getPermissions().addAll(userPermissions);
        groupRepository.save(group);
        return mapToDto(group.getPermissions());
    }

    @Override
    public Collection<UserPermissionResponse> unAssignPermissions(AssignUserPermissionRequest request) {
        val group = groupRepository.findById(request.getRoleId())
                .orElseThrow(() -> new RecordNotFoundException("Role not found"));
        val userPermissions = userPermissionRepository.findAllById(request.getAuthoritiesId());
        group.getPermissions().removeAll(userPermissions);
        groupRepository.save(group);
        return mapToDto(group.getPermissions());
    }

}
