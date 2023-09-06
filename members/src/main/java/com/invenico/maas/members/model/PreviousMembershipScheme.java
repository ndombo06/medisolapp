package com.invenico.maas.members.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class PreviousMembershipScheme {

  @Column(name = "ps_scheme_name")
  private String schemeName;

  @Column(name = "ps_membership_number")
  private String membershipNo;

  @Column(name = "ps_start_date")
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
  private LocalDate startDate;

  @Column(name = "ps_end_date")
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
  private LocalDate endDate;
}
