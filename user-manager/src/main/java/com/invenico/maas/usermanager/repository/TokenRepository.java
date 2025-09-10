package com.invenico.maas.usermanager.repository;


import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.usermanager.model.Token;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TokenRepository extends BaseRepository<Token> {
    @Query(value = "select * from token t where t.token=:token", nativeQuery = true)
    Optional<Token> findByToken(@Param("token") String token);

    Token findByUserId(Long id);

    boolean existsByToken(String tokenValue);

    @Query(value = "select * from token t where t.user_id =:userid order by t.date_created desc",
            nativeQuery = true)
    Optional<Token> findLastToken(@Param("userid") Long userId);

    @Query(value = "select * from token t where t.token=:otp and t.user_id=:userId", nativeQuery = true)
    Token findByTokenAndUserId(@Param("otp") String otp, @Param("userId") long userId);
}
