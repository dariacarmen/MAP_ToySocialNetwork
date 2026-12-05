package socialnetwork.utils.observer;

/**
 * An object that notifies its observers when it changes (Observer pattern).
 * @param <E> the type of the events
 */
public interface Observable<E> {
    /**
     * Registers an observer.
     * @param observer the observer to add
     */
    void addObserver(Observer<E> observer);
    /**
     * Removes an observer.
     * @param observer the observer to remove
     */
    void removeObserver(Observer<E> observer);
    /**
     * Notifies all the observers.
     * @param event the event that describes the change
     */
    void notifyObservers(E event);
}
