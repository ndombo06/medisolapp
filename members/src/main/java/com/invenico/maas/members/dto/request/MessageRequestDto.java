package com.invenico.maas.members.dto.request;

import com.invenico.maas.members.enums.FeedbackSenderRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MessageRequestDto {

    @NotBlank(message = "Sender id is required")
    private String senderId;

    @NotNull(message = "Sender role is required")
    private FeedbackSenderRole senderRole;

    @Size(max = 500, message = "The message should be a maximum of 500 characters")
    @NotBlank(message = "Message is required")
    private String message;
}