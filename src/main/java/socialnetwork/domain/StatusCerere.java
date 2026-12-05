package socialnetwork.domain;
/**
 * The status of a friend request.
 */
public enum StatusCerere {
    /** The request was sent and has no answer yet. */
    PENDING,
    /** The invited user accepted the request; the friendship was saved. */
    APPROVED,
    /** The invited user rejected the request. */
    REJECTED
}