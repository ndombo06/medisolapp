package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.MemberStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusRequest {

    @JsonIgnore
    @NotNull
    private Long memberId;

    @NotNull(message = "Member status should be provided")
    private MemberStatus memberStatus;

}
