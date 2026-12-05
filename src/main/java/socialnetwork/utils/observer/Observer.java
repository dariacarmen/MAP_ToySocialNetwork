package socialnetwork.utils.observer;

/**
 * An object that is notified when an {@link Observable} changes (Observer pattern).
 * @param <E> the type of the events
 */
public interface Observer<E> {

    /**
     * Called by the observable after a change.
     * @param event the event that describes the change
     */
    void update(E event);
}
