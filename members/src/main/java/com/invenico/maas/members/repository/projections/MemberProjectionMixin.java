package com.invenico.maas.members.repository.projections;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public abstract class MemberProjectionMixin {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    public abstract LocalDate getDob();

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    public abstract LocalDate getJoinDate();

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    public abstract LocalDate getNextBillingDate();
}
