package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.Feedback;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends BaseRepository<Feedback> {
    Optional<Feedback> findByReference(String reference);

    @Query("select f from Feedback f where f.memberNumber =:memberNumber order by f.id desc")
    List<Feedback> findAllByMemberNumber(@Param("memberNumber") String memberNumber);
}
