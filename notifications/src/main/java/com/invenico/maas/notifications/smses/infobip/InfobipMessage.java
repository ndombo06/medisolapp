package com.invenico.maas.notifications.smses.infobip;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class InfobipMessage {

    @JsonProperty("sender")
    private String sender;

    @JsonProperty("destinations")
    private List<InfobipDestination> destinations;

    @JsonProperty("content")
    private InfobipContent content;
}