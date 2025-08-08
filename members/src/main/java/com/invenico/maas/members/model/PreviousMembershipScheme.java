package com.invenico.maas.members.model;

import static java.util.Objects.isNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.commons.exceptions.InvalidArgumentException;
import com.invenico.maas.members.dto.LocalDateIntervalDTO;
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
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
  private LocalDate startDate;

  @Column(name = "ps_end_date")
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
  private LocalDate endDate;

  public void isOverlapping(PreviousMembershipScheme scheme) {
    final LocalDate thisFromDate = this.getStartDate();
    final LocalDate thisEndDate = this.getEndDate();

    final LocalDate thatFromDate = scheme.getStartDate();
    LocalDate thatEndDate = scheme.getEndDate();

    final LocalDateIntervalDTO thisInterval = LocalDateIntervalDTO.create(thisFromDate,
        thisEndDate);
    final LocalDateIntervalDTO thatInterval = LocalDateIntervalDTO.create(thatFromDate,
        thatEndDate);

    if (thisInterval.containsPortionOf(thatInterval) || thatInterval.containsPortionOf(
        thisInterval)) {
      throw new InvalidArgumentException("Previous scheme dates are overlapping");
    }
  }

  public void validateNullValues() {
    final LocalDate thisFromDate = this.getStartDate();
    final LocalDate thisEndDate = this.getEndDate();

    if (isNull(thisEndDate) || isNull(thisFromDate)) {
      throw new InvalidArgumentException("Previous scheme start and end dates must be provided.");
    }

    if (thisEndDate.isBefore(thisFromDate)) {
      throw new InvalidArgumentException("Invalid previous scheme date range");
    }
  }
}
