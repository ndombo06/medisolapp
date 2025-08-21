package com.invenico.maas.usermanager.dto.infobip;

import com.fasterxml.jackson.annotation.JsonProperty;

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

    public InfobipMessageStatus() {
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}