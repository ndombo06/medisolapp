package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.FeedbackRequestDto;
import com.invenico.maas.members.dto.response.FeedbackResponseDto;
import com.invenico.maas.members.enums.FeedbackStatus;
import com.invenico.maas.members.enums.FeedbackType;
import com.invenico.maas.members.model.Feedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface FeedbackService {

    FeedbackResponseDto submitFeedback(FeedbackRequestDto dto);

    Page<Feedback> findByProviderStatusType(Long serviceProviderId, FeedbackStatus status, FeedbackType type,
                                            PageRequest pageRequest);

    List<Feedback> findFeedbackByMember();
}
