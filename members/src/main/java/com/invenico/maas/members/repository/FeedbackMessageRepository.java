package com.invenico.maas.members.repository;

import com.invenico.maas.members.model.FeedbackMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackMessageRepository extends JpaRepository<FeedbackMessage, Long> {
    List<FeedbackMessage> findByFeedbackReferenceOrderBySentAtAsc(String reference);
}
