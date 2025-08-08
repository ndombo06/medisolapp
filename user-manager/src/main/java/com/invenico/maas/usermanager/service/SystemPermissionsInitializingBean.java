package com.invenico.maas.usermanager.service;

import com.invenico.maas.usermanager.model.*;
import com.invenico.maas.usermanager.repository.GroupRepository;
import com.invenico.maas.usermanager.repository.UserPermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class SystemPermissionsInitializingBean implements InitializingBean {

    private final UserPermissionRepository userPermissionRepository;

    private final GroupRepository groupRepository;

    @Override
    @Transactional
    public void afterPropertiesSet() {

        val nonPersistedPermissions = Arrays.stream(SystemPermissions.values())
                .filter(systemPermissions -> !userPermissionRepository.existsByAuthority(systemPermissions.name()))
                .map(systemPermission -> UserPermission.builder()
                        .authority(systemPermission.name())
                        .category(new PermissionCategory(systemPermission.getPermissionCategory()))
                        .description(systemPermission.getDescription() + " " + systemPermission.getResource())
                        .build())
                .collect(Collectors.toList());

        if (!nonPersistedPermissions.isEmpty()) {
            log.info("######### Saving user permissions: {}", nonPersistedPermissions);
            userPermissionRepository.saveAll(nonPersistedPermissions);
        }

        val superAdmin = groupRepository.findByName(SystemGroups.SUPER_ADMIN.name())
                .orElseGet(() -> {
                    log.info("##### Creating ADMIN group");
                    val adminGroup = Group.builder().name(SystemGroups.SUPER_ADMIN.name()).build();
                    return groupRepository.save(adminGroup);
                });

        saveGroupPermission(superAdmin);

        val admin = groupRepository.findByName(SystemGroups.ADMIN.name())
                .orElseGet(() -> {
                    log.info("##### Creating ADMIN group");
                    val adminGroup = Group.builder().name(SystemGroups.ADMIN.name()).build();
                    return groupRepository.save(adminGroup);
                });

        saveGroupPermission(admin);
    }

    private void saveGroupPermission(Group group) {
        if (group.getPermissions().size() != SystemPermissions.values().length) {

            val permissions = Arrays.stream(SystemPermissions.values())
                    .map(systemPermission -> userPermissionRepository.findByAuthority(systemPermission.name())
                            .orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            group.setPermissions(permissions);

            groupRepository.save(group);
        }
    }
}
