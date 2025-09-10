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

    public static LocalDate[] getBillingPeriodRangeFromKey(final String periodKey) {
        if (periodKey.matches("\\d{4}-\\d{2}")) { // MONTHLY e.g., 2025-07
            YearMonth ym = YearMonth.parse(periodKey);
            LocalDate start = ym.atDay(1);
            LocalDate end = ym.atEndOfMonth();
            return new LocalDate[]{start, end};
        } else if (periodKey.matches("\\d{4}-Q[1-4]")) { // QUARTERLY e.g., 2025-Q3
            int year = Integer.parseInt(periodKey.substring(0, 4));
            int quarter = Integer.parseInt(periodKey.substring(6));
            int startMonth = (quarter - 1) * 3 + 1;
            LocalDate start = LocalDate.of(year, startMonth, 1);
            LocalDate end = start.plusMonths(2).withDayOfMonth(start.plusMonths(2).lengthOfMonth());
            return new LocalDate[]{start, end};
        } else if (periodKey.matches("\\d{4}-H[12]")) { // HALF-YEARLY e.g., 2025-H2
            int year = Integer.parseInt(periodKey.substring(0, 4));
            String half = periodKey.substring(5);
            LocalDate start, end;
            if ("H1".equals(half)) {
                start = LocalDate.of(year, 1, 1);
                end = LocalDate.of(year, 6, 30);
            } else {
                start = LocalDate.of(year, 7, 1);
                end = LocalDate.of(year, 12, 31);
            }
            return new LocalDate[]{start, end};
        } else if (periodKey.matches("\\d{4}")) { // YEARLY e.g., 2025
            int year = Integer.parseInt(periodKey);
            LocalDate start = LocalDate.of(year, 1, 1);
            LocalDate end = LocalDate.of(year, 12, 31);
            return new LocalDate[]{start, end};
        } else {
            throw new IllegalArgumentException("Invalid billing period key: " + periodKey);
        }
    }

}
