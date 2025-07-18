package com.invenico.maas.members.repository;

import com.invenico.maas.members.enums.BiometricDataIndicator;
import com.invenico.maas.members.model.MemberBiometrics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberBiometricsRepository extends JpaRepository<MemberBiometrics, String> {
    boolean existsByMemberIdAndIndicatorAndData(Long memberId, BiometricDataIndicator indicator, String data);
}
