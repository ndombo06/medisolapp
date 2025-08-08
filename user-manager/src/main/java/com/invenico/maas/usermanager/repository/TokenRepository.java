package com.invenico.maas.usermanager.repository;


import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.usermanager.model.Token;
import com.invenico.maas.usermanager.model.User;
import java.util.Optional;

public interface TokenRepository extends BaseRepository<Token> {
    Optional<Token> findByToken(String token);

    Token findByUserId(Long id);

    boolean existsByToken(String tokenValue);

    Optional<Token> findTopByUserAndExpiredFalseAndUsedFalseOrderByDateCreatedDesc(User user);

}
