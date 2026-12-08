package station.logging;

import java.time.Instant;

public record LogEvent(
    String timestamp,
    Level level,
    String source,
    String message
) {
    public enum Level {
        INFO,
        ERROR,
        ALERT,
    }

    public LogEvent(Level level, String source, String message) {
        this(getCurrentTimestamp(), level, source, message);
    }

    public static String getCurrentTimestamp() {
        return Instant.now().toString();
    }
}
