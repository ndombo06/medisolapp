package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.enums.FeedbackStatus;
import com.invenico.maas.members.enums.FeedbackType;
import com.invenico.maas.members.model.Feedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends BaseRepository<Feedback> {
    Optional<Feedback> findByReference(String reference);

    @Query("""
                SELECT f
                FROM Feedback f
                WHERE (:providerId IS NULL OR f.serviceProviderId = :providerId)
                  AND (:status IS NULL OR f.status = :status)
                  AND (:type IS NULL OR f.type = :type)
            """)
    Page<Feedback> findByProviderStatusType(
            @Param("providerId") Long providerId,
            @Param("status") FeedbackStatus status,
            @Param("type") FeedbackType type,
            Pageable pageable
    );


    @Query("select f from Feedback f where f.memberNumber =:memberNumber")
    List<Feedback> findAllByMemberNumber(@Param("memberNumber") String memberNumber);
}
