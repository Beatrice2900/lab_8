package domain.reports;

import domain.entities.RequestStatus;
import domain.entities.User;

import java.time.LocalDateTime;

/**
 * One entry of the activity history of a user: a friendship or a friend request.
 *
 * @param date      when the friendship was created or the request was sent
 * @param type      the kind of the entry
 * @param otherUser the other user involved
 * @param status    the status of the request, or {@code null} for a friendship
 */
public record HistoryEntry(LocalDateTime date, HistoryType type, User otherUser, RequestStatus status) {
}
