package domain.entities;

import java.time.LocalDateTime;

/**
 * Represents a friend request sent from one user to another.
 * A request is identified by a {@code Long} id and has a sender, a receiver,
 * a status and the moment it was sent.
 */
public class CererePrietenie extends Entity<Long> {
    private final Long from;
    private final Long to;
    private RequestStatus status;
    private final LocalDateTime date;

    /**
     * Creates a friend request.
     *
     * @param id     the id of the request
     * @param from   the id of the user who sends the request
     * @param to     the id of the user who receives the request
     * @param status the status of the request
     * @param date   the moment the request was sent
     */
    public CererePrietenie(Long id, Long from, Long to, RequestStatus status, LocalDateTime date) {
        setId(id);
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    /**
     * Returns the id of the user who sent the request.
     *
     * @return the id of the sender
     */
    public Long getFrom() {
        return from;
    }

    /**
     * Returns the id of the user who received the request.
     *
     * @return the id of the receiver
     */
    public Long getTo() {
        return to;
    }

    /**
     * Returns the status of the request.
     *
     * @return the status
     */
    public RequestStatus getStatus() {
        return status;
    }

    /**
     * Changes the status of the request.
     *
     * @param status the new status
     */
    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    /**
     * Returns the moment the request was sent.
     *
     * @return the date of the request
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Returns a textual representation of the request.
     *
     * @return the request as a string
     */
    @Override
    public String toString() {
        return getId() + " " + from + " -> " + to + " " + status + " " + date;
    }
}