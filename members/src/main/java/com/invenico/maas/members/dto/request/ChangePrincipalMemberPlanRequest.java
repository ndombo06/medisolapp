package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class ChangePrincipalMemberPlanRequest {

  @NotBlank(message = "Member number should be provided")
  private String memberNumber;

  @NotBlank(message = "Member name should be provided")
  private String memberName;

  @NotNull(message = "Old plan should be provided")
  private Long oldPlanId;

  @NotNull(message = "New plan should be provided")
  private Long newPlanId;

  @NotNull(message = "Start date should be provided")
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
  private LocalDate startDate;

  private boolean changeWholeFamily;

}
