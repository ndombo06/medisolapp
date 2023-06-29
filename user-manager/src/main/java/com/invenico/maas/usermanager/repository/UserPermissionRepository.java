package com.invenico.maas.usermanager.repository;


import com.invenico.maas.usermanager.model.UserPermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface UserPermissionRepository extends JpaRepository<UserPermission, Long> {
    Optional<UserPermission> findByAuthority(String authority);
    boolean existsByAuthority(String authority);
}
