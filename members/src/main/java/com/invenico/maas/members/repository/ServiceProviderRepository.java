package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.ServiceProvider;
import org.springframework.data.jpa.repository.Query;

public interface ServiceProviderRepository extends BaseRepository<ServiceProvider> {

    @Query("SELECT COUNT(c.id) FROM ServiceProvider c")
    long countAll();
}
