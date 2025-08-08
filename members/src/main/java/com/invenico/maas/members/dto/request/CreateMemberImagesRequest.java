package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateMemberImagesRequest {

    @NotBlank(message = "Self image is required")
    private String memberImageFileName;

    @NotBlank(message = "Id front image is required")
    private String idFrontImageFileName;

    @NotBlank(message = "Id back image is required")
    private String idBackImageFileName;

    @JsonIgnore
    @NotNull(message = "Member is required")
    private Long memberId;

}
