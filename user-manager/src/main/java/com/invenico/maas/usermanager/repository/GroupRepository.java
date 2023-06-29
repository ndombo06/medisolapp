package com.invenico.maas.usermanager.repository;



import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.usermanager.model.Group;

import java.util.Locale;
import java.util.Optional;

public interface GroupRepository extends BaseRepository<Group> {
    boolean existsByName(String name);

    Optional<Group> findByName(String admin);

    boolean existsByNameIgnoreCase(String name);

    Optional<Group> findByNameIgnoreCase(String name);
}
