package com.invenico.maas.commons.jpa;

import com.invenico.maas.commons.enums.Parameters;
import com.invenico.maas.commons.model.SystemConfigs;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SystemConfigsRepository extends BaseRepository<SystemConfigs> {
    @Query(value = "select s.value from SystemConfigs s where s.parameter =:parameter")
    Optional<String> findValueByParameter(@Param("parameter") Parameters parameter);

    Optional<SystemConfigs> findByParameter(Parameters parameter);
}
