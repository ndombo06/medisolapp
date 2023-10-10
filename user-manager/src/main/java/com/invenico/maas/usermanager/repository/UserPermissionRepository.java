package com.invenico.maas.usermanager.repository;


import com.invenico.maas.usermanager.model.UserPermission;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;


public interface UserPermissionRepository extends JpaRepository<UserPermission, Long> {
    Optional<UserPermission> findByAuthority(String authority);
    boolean existsByAuthority(String authority);
}
