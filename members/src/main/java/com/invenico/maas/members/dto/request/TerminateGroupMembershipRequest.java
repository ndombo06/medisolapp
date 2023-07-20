package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class TerminateGroupMembershipRequest {

  @NotNull(message = "Employer should be provided")
  private Long employerId;

  @NotNull(message = "Termination date should be provided")
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
  private LocalDate terminationDate;

  @NotBlank(message = "Reason for termination should be provided")
  private String reasonForTermination;

  @NotBlank(message = "Document number should be provided")
  private String documentNumber;

}
