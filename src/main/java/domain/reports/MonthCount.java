package domain.reports;

import java.time.YearMonth;

/**
 * The number of new friendships created in a given month.
 *
 * @param month the month
 * @param count how many friendships were created in that month
 */
public record MonthCount(YearMonth month, long count) {
}
