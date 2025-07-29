package com.invenico.maas.members.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageResponseDto {
    private String senderId;
    private String senderRole;
    private String message;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", timezone = "Africa/Harare")
    private LocalDateTime sentAt;
    private String username;
}