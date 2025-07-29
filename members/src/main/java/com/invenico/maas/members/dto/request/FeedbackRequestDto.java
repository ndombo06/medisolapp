package com.invenico.maas.members.dto.request;

import com.invenico.maas.members.enums.FeedbackType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FeedbackRequestDto {

    @NotBlank(message = "Member member should be provided")
    private String memberNumber;

    @NotNull(message = "Type should be provided")
    private FeedbackType type;

    @NotBlank(message = "Description should be provided")
    private String description;

    @NotBlank(message = "Visit should be provided")
    private String visitId;
}
