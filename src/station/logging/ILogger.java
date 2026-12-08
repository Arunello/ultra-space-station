package station.logging;

public interface ILogger {
    ILogger NONE = new NullLogger();

    void log(LogEvent event);
    void setFormatter(ILogFormatter formatter);

    default void info(String source, String message) {
        log(new LogEvent(LogEvent.Level.INFO, source, message));
    }

    default void alert(String source, String message) {
        log(new LogEvent(LogEvent.Level.ALERT, source, message));
    }
}
