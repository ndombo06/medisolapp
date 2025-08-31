package com.invenico.maas.notifications.smses.infobip;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class InfobipMessageStatus {
    
    @JsonProperty("groupId")
    private Integer groupId;
    
    @JsonProperty("groupName")
    private String groupName;
    
    @JsonProperty("id")
    private Integer id;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("description")
    private String description;
}