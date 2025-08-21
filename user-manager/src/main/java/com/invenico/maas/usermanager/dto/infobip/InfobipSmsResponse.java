package com.invenico.maas.usermanager.dto.infobip;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class InfobipSmsResponse {
    
    @JsonProperty("bulkId")
    private String bulkId;
    
    @JsonProperty("messages")
    private List<InfobipMessageResponse> messages;

    public InfobipSmsResponse() {
    }

    public String getBulkId() {
        return bulkId;
    }

    public void setBulkId(String bulkId) {
        this.bulkId = bulkId;
    }

    public List<InfobipMessageResponse> getMessages() {
        return messages;
    }

    public void setMessages(List<InfobipMessageResponse> messages) {
        this.messages = messages;
    }
}