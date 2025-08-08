package com.invenico.maas.usermanager.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.usermanager.model.AccessToken;

import java.util.Optional;

public interface AccessTokenRepository extends BaseRepository<AccessToken> {
    Optional<AccessToken> findByUsername(String username);
}
