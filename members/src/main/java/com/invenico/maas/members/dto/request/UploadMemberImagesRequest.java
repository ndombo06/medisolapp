package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.FileTypes;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UploadMemberImagesRequest {
    @NotBlank(message = "File name is required")
    private String fileName;

    @NotNull(message = "File type is required")
    private FileTypes fileType;

    @JsonIgnore
    @NotNull(message = "Member is required")
    private Long memberId;

}
