package station.logging;

import com.google.gson.Gson;

public interface ILogFormatter {
    String format(LogEvent event);

    static ILogFormatter createFormatter(String type) {
        return switch (type) {
            case "text" -> new TextFormatter();
            case "json" -> new JsonFormatter();
            case "csv" -> new CsvFormatter();
            default -> throw new IllegalArgumentException(
                "Допустимые форматы: text, json, csv."
            );
        };
    }
}

final class TextFormatter implements ILogFormatter {

    @Override
    public String format(LogEvent event) {
        return "[%s] [%s] [%s] %s".formatted(
            event.timestamp(),
            event.level(),
            event.source(),
            event.message()
        );
    }
}

final class JsonFormatter implements ILogFormatter {

    private final Gson gson = new Gson();

    @Override
    public String format(LogEvent event) {
        return gson.toJson(event);
    }
}

final class CsvFormatter implements ILogFormatter {

    @Override
    public String format(LogEvent event) {
        return String.join(
            ";",
            field(event.timestamp()),
            event.level().name(),
            field(event.source()),
            field(event.message())
        );
    }

    private String field(String value) {
        String clean = value
            .replace(';', ' ')
            .replace('\r', ' ')
            .replace('\n', ' ');
        if (clean.contains("\"")) return (
            "\"" + clean.replace("\"", "\"\"") + "\""
        );
        return clean;
    }
}
