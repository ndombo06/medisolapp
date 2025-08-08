package com.invenico.maas.members.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MemberSummary {
    private String memberNumber;
    private String firstName;
    @JsonProperty("lastName")
    private String surname;
}