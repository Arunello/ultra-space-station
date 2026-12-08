package station.events;

import java.util.*;

public class ModuleEvents {

    private final List<IObserver> observers = new ArrayList<>();

    public void subscribe(IObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(IObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(ModuleEvent event) {
        for (IObserver observer : new ArrayList<>(observers)) {
            observer.onModuleEvent(event);
        }
    }
}
