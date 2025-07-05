package com.invenico.maas.members.utils;

import com.invenico.maas.members.enums.BillingCycle;

import java.time.LocalDate;
import java.time.YearMonth;

public class BillingCycleUtil {

    public static LocalDate cycleStart(LocalDate date, BillingCycle cycle) {
        return switch (cycle) {
            case MONTHLY -> date.withDayOfMonth(1);
            case QUARTERLY -> {
                int q = ((date.getMonthValue() - 1) / 3) * 3 + 1;
                yield date.withMonth(q).withDayOfMonth(1);
            }
            case HALF_YEARLY -> (date.getMonthValue() <= 6)
                    ? date.withMonth(1).withDayOfMonth(1)
                    : date.withMonth(7).withDayOfMonth(1);
            case YEARLY -> date.withMonth(1).withDayOfMonth(1);
        };
    }

    public static LocalDate nextCycleStart(LocalDate start, BillingCycle cycle) {
        return switch (cycle) {
            case MONTHLY -> start.plusMonths(1);
            case QUARTERLY -> start.plusMonths(3);
            case HALF_YEARLY -> start.plusMonths(6);
            case YEARLY -> start.plusYears(1);
        };
    }

    public static String getBillingPeriodKey(final BillingCycle cycle, final LocalDate date) {
        return switch (cycle) {
            case MONTHLY -> YearMonth.from(date).toString(); // e.g., "2025-07"
            case QUARTERLY -> {
                int quarter = ((date.getMonthValue() - 1) / 3) + 1;
                yield date.getYear() + "-Q" + quarter;
            }
            case HALF_YEARLY -> date.getYear() + (date.getMonthValue() <= 6 ? "-H1" : "-H2");
            case YEARLY -> String.valueOf(date.getYear());
        };
    }
}
