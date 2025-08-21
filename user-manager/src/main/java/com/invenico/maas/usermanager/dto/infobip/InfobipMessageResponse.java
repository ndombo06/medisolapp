package com.invenico.maas.usermanager.dto.infobip;

import com.fasterxml.jackson.annotation.JsonProperty;

public class InfobipMessageResponse {
    
    @JsonProperty("to")
    private String to;
    
    @JsonProperty("status")
    private InfobipMessageStatus status;
    
    @JsonProperty("messageId")
    private String messageId;

    public InfobipMessageResponse() {
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public InfobipMessageStatus getStatus() {
        return status;
    }

    public void setStatus(InfobipMessageStatus status) {
        this.status = status;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }
}