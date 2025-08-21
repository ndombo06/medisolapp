package com.invenico.maas.notifications.smses.infobip;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class InfobipMessageResponse {
    
    @JsonProperty("to")
    private String to;
    
    @JsonProperty("status")
    private InfobipMessageStatus status;
    
    @JsonProperty("messageId")
    private String messageId;

}