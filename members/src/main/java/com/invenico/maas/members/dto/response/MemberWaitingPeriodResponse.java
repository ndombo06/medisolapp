package com.invenico.maas.members.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.MemberWaitingPeriod;
import lombok.Data;

import java.time.LocalDate;

@Data
public class MemberWaitingPeriodResponse {

    private Long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate startDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate endDate;

    private Benefit benefit;

    public static MemberWaitingPeriodResponse fromEntity(MemberWaitingPeriod memberWaitingPeriod) {
        MemberWaitingPeriodResponse response = new MemberWaitingPeriodResponse();
        response.setId(memberWaitingPeriod.getId());
        response.setBenefit(memberWaitingPeriod.getBenefit());
        response.setStartDate(memberWaitingPeriod.getStartDate());
        response.setEndDate(memberWaitingPeriod.getEndDate());
        return response;
    }


}
