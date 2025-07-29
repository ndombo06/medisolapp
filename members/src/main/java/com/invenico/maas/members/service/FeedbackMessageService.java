package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.MessageRequestDto;
import com.invenico.maas.members.dto.response.MessageResponseDto;

import java.util.List;

public interface FeedbackMessageService {
    void postMessage(String reference, MessageRequestDto dto);

    List<MessageResponseDto> getMessages(String reference);
}
