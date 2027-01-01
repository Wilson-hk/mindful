package local.hank.mindful;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/** Only daily totals. 0..4 are entry choices and 5 is the legacy, unattributed exit count. */
final class History {
    static final int LEGACY_HOME = 5, EXTEND = 6, HOME = 11, SIZE = 16;
    static final int DAY = 0, WEEK = 1, MONTH = 2;

    static String key(LocalDate date, int bucket) { return "h." + date + "." + bucket; }

    static LocalDate start(LocalDate day, int period) {
        if (period == WEEK) return day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        if (period == MONTH) return day.withDayOfMonth(1);
        return day;
    }

    static LocalDate move(LocalDate start, int period, int delta) {
        if (period == WEEK) return start.plusWeeks(delta);
        if (period == MONTH) return start.plusMonths(delta);
        return start.plusDays(delta);
    }

    interface Read { int count(String key); }

    static int[] totals(LocalDate day, int period, Read read) {
        LocalDate from = start(day, period), end = move(from, period, 1);
        int[] result = new int[SIZE];
        for (LocalDate d = from; d.isBefore(end); d = d.plusDays(1))
            for (int i = 0; i < SIZE; i++) result[i] += read.count(key(d, i));
        return result;
    }

    static int homes(int[] totals) {
        int sum = totals[LEGACY_HOME];
        for (int i = 0; i <= 4; i++) sum += totals[HOME+i];
        return sum;
    }
}
