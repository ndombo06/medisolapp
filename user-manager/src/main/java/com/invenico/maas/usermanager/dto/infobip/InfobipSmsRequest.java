package com.invenico.maas.usermanager.dto.infobip;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class InfobipSmsRequest {
    
    @JsonProperty("messages")
    private List<InfobipMessage> messages;

    public InfobipSmsRequest() {
    }

    public InfobipSmsRequest(List<InfobipMessage> messages) {
        this.messages = messages;
    }

    public List<InfobipMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<InfobipMessage> messages) {
        this.messages = messages;
    }
}