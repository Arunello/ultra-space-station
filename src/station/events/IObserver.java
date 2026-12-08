package station.events;

public interface IObserver {
    void onModuleEvent(ModuleEvent event);
}
