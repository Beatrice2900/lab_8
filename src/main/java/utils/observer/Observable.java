package utils.observer;

public interface Observable {
    /**
     * Registers an observer.
     *
     * @param observer the observer to add
     */
    void addObserver(Observer observer);

    /**
     * Removes an observer.
     *
     * @param observer the observer to remove
     */
    void removeObserver(Observer observer);

    /**
     * Notifies all the registered observers.
     */
    void notifyObservers();
}
