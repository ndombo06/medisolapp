package com.invenico.maas.usermanager.dto.infobip;

import com.fasterxml.jackson.annotation.JsonProperty;

public class InfobipContent {
    
    @JsonProperty("text")
    private String text;

    public InfobipContent() {
    }

    public InfobipContent(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}