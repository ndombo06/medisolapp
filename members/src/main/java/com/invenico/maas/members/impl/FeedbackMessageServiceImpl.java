package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.members.dto.request.MessageRequestDto;
import com.invenico.maas.members.dto.response.MessageResponseDto;
import com.invenico.maas.members.enums.FeedbackSenderRole;
import com.invenico.maas.members.enums.FeedbackStatus;
import com.invenico.maas.members.mappers.FeedbackMapper;
import com.invenico.maas.members.model.Feedback;
import com.invenico.maas.members.model.FeedbackMessage;
import com.invenico.maas.members.repository.FeedbackMessageRepository;
import com.invenico.maas.members.repository.FeedbackRepository;
import com.invenico.maas.members.service.FeedbackMessageService;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackMessageServiceImpl implements FeedbackMessageService {

    private final FeedbackRepository feedbackRepository;
    private final FeedbackMessageRepository feedbackMessageRepository;
    private final FeedbackMapper feedbackMapper;
    private final AuthenticatedUserUtil authenticatedUserUtil;

    @Override
    public void postMessage(final String reference, final MessageRequestDto dto) {
        final Feedback feedback = feedbackRepository.findByReference(reference)
                .orElseThrow(() -> new RecordNotFoundException("Feedback not found"));

        if (FeedbackStatus.NEW == feedback.getStatus() &&
                FeedbackSenderRole.STAFF == dto.getSenderRole()) {
            feedback.setStatus(FeedbackStatus.RESPONDED);
            feedbackRepository.save(feedback);
        }

        final FeedbackMessage message = new FeedbackMessage();
        message.setFeedback(feedback);
        message.setSenderId(dto.getSenderId());
        message.setSenderRole(dto.getSenderRole().name());
        message.setMessage(dto.getMessage());
        message.setUsername(authenticatedUserUtil.getUsername());

        feedbackMessageRepository.save(message);
    }

    @Override
    public List<MessageResponseDto> getMessages(final String reference) {
        return feedbackMessageRepository.findByFeedbackReferenceOrderBySentAtAsc(reference)
                .stream()
                .map(feedbackMapper::map)
                .toList();
    }
}
