package com.invenico.maas.usermanager.dto.infobip;

import com.fasterxml.jackson.annotation.JsonProperty;

public class InfobipDestination {
    
    @JsonProperty("to")
    private String to;

    public InfobipDestination() {
    }

    public InfobipDestination(String to) {
        this.to = to;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }
}