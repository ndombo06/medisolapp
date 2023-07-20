package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class TerminateDependentMembershipRequest {

  @NotBlank(message = "Member number should be provided")
  private String memberNumber;

  @NotNull(message = "Termination date should be provided")
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
  private LocalDate terminationDate;

  @NotBlank(message = "Reason for termination should be provided")
  private String reasonForTermination;

  @NotBlank(message = "Document number should be provided")
  private String documentNumber;

}
