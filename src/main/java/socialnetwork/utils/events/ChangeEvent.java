package socialnetwork.utils.events;

/**
 * The event sent by a service to its observers after a change.
 * @param type the kind of change
 * @param data the entity that changed (may be {@code null})
 */
public record ChangeEvent(ChangeEventType type, Object data) {
}
