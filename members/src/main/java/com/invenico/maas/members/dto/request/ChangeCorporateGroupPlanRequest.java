package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class ChangeCorporateGroupPlanRequest {

  @NotNull(message = "Employer should be provided")
  private Long employerId;

  @NotNull(message = "Old plan should be provided")
  private Long oldPlanId;

  @NotNull(message = "New plan should be provided")
  private Long newPlanId;

  @NotNull(message = "Start date should be provided")
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
  private LocalDate startDate;

}
