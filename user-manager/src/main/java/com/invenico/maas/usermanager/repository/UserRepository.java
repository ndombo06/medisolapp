package com.invenico.maas.usermanager.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface UserRepository extends BaseRepository<User> {
    Optional<User> findByUsername(String username);

    Page<User> findByGroup(Group group, Pageable pageable);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Page<User> findAllByServiceProviderId(Long serviceProviderId, Pageable pageRequest);
}
