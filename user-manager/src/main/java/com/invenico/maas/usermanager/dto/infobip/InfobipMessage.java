package com.invenico.maas.usermanager.dto.infobip;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class InfobipMessage {
    
    @JsonProperty("sender")
    private String sender;
    
    @JsonProperty("destinations")
    private List<InfobipDestination> destinations;
    
    @JsonProperty("content")
    private InfobipContent content;

    public InfobipMessage() {
    }

    public InfobipMessage(String sender, List<InfobipDestination> destinations, InfobipContent content) {
        this.sender = sender;
        this.destinations = destinations;
        this.content = content;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public List<InfobipDestination> getDestinations() {
        return destinations;
    }

    public void setDestinations(List<InfobipDestination> destinations) {
        this.destinations = destinations;
    }

    public InfobipContent getContent() {
        return content;
    }

    public void setContent(InfobipContent content) {
        this.content = content;
    }
}