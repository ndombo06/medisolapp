package com.invenico.maas.members.repository;

import com.invenico.maas.members.enums.BiometricDataIndicator;
import com.invenico.maas.members.model.MemberBiometrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MemberBiometricsRepository extends JpaRepository<MemberBiometrics, String> {
    boolean existsByMemberIdAndIndicatorAndData(Long memberId, BiometricDataIndicator indicator, String data);

    @Query(value = "SELECT * FROM member_biometrics WHERE member_id =:memberId", nativeQuery = true)
    List<MemberBiometrics> findByMemberId(@Param("memberId") Long memberId);

    List<MemberBiometrics> findByMemberIdAndIndicator(Long memberId, BiometricDataIndicator indicator);
}
