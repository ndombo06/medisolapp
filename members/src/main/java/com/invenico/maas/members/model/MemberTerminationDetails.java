package com.invenico.maas.members.model;

import jakarta.persistence.Embeddable;
import java.time.LocalDate;
import lombok.Data;

@Data
@Embeddable
public class MemberTerminationDetails {

  private LocalDate terminationDate;

  private String reasonForTermination;

  private String documentNumber;

  public static MemberTerminationDetails fromRequest(LocalDate terminationDate,
      String reasonForTermination,
      String documentNumber) {
    MemberTerminationDetails memberTerminationDetails = new MemberTerminationDetails();
    memberTerminationDetails.setTerminationDate(terminationDate);
    memberTerminationDetails.setReasonForTermination(reasonForTermination);
    memberTerminationDetails.setDocumentNumber(documentNumber);
    return memberTerminationDetails;
  }

}
