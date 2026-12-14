package domain.entities;


/**
 * The status of a friend request.
 */
public enum RequestStatus {
    /** The request was sent and the receiver has not answered yet. */
    PENDING,
    /** The receiver accepted the request. */
    APPROVED,
    /** The receiver rejected the request. */
    REJECTED
}
