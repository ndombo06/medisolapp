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
public class InfobipSmsResponse {
    
    @JsonProperty("bulkId")
    private String bulkId;
    
    @JsonProperty("messages")
    private List<InfobipMessageResponse> messages;

}