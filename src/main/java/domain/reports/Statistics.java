package domain.reports;

import java.util.List;


/**
 * The statistics report: the number of requests for each status and the number of new
 * friendships for each month.
 *
 * @param requestsPerStatus   the number of requests for each status
 * @param friendshipsPerMonth the number of new friendships for each month
 */
public record Statistics(List<StatusCount> requestsPerStatus, List<MonthCount> friendshipsPerMonth) {
}
