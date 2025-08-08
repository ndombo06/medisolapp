package com.invenico.maas.members.repository;

import com.invenico.maas.members.model.BiometricAuth;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BiometricAuthRepository extends JpaRepository<BiometricAuth, String> {
    Optional<BiometricAuth> findByAuthIdAndUsedFalse(String authId);
}
