package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.SystemSettings;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SystemSettingsRepository extends BaseRepository<SystemSettings> {
    @Query(value = "select s.value from SystemSettings s where s.parameter =:parameter")
    Optional<String> findByParameter(@Param("parameter") String parameter);
}
