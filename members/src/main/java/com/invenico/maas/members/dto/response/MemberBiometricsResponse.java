package com.invenico.maas.members.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.invenico.maas.members.dto.request.BiometricData;
import lombok.Data;

import java.util.List;

@Data
public class MemberBiometricsResponse {
    private String memberNumber;
    private String firstName;
    @JsonProperty("lastName")
    private String surname;
    private List<BiometricData> biometricData;
    private int numberOfBioRecords;
}
