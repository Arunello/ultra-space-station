package station.logging;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

public final class LoggingProxy implements ILogger {

    private ILogger currentLogger = ILogger.NONE;
    private ILogFormatter formatter = new TextFormatter();

    @Override
    public void log(LogEvent event) {
        try {
            currentLogger.log(event);
        } catch (UncheckedIOException e) {
            setLogger(ILogger.NONE);
            System.err.println(
                "Запись журнала отключена: " + e.getCause().getMessage()
            );
        }
    }

    public void setLogger(ILogger logger) {
        logger.setFormatter(formatter);
        currentLogger = logger;
    }

    @Override
    public void setFormatter(ILogFormatter formatter) {
        currentLogger.setFormatter(Objects.requireNonNull(formatter));
        this.formatter = formatter;
    }

    public void setFormatterFromString(String type) {
        setFormatter(ILogFormatter.createFormatter(type));
    }

    public void setLoggerFromString(String type, String file) {
        if (!type.equals("file") && file != null) {
            throw new IllegalArgumentException(
                "Имя файла указывается только для set_logger file."
            );
        }
        switch (type) {
            case "null" -> setLogger(ILogger.NONE);
            case "console" -> setLogger(new ConsoleLogger());
            case "file" -> {
                if (
                    file == null || file.isBlank()
                ) throw new IllegalArgumentException(
                    "Укажите файл: set_logger file <путь>."
                );
                try {
                    setLogger(new FileLogger(Path.of(file)));
                } catch (IOException e) {
                    throw new IllegalArgumentException(
                        "Не удалось открыть журнал: " + e.getMessage(),
                        e
                    );
                }
            }
            default -> throw new IllegalArgumentException(
                "Допустимые логгеры: console, file, null."
            );
        }
    }
}

final class NullLogger implements ILogger {

    @Override
    public void log(LogEvent event) {}

    @Override
    public void setFormatter(ILogFormatter formatter) {}
}

abstract class OutputLogger implements ILogger {

    private ILogFormatter formatter = new TextFormatter();

    @Override
    public void setFormatter(ILogFormatter formatter) {
        this.formatter = formatter;
    }

    @Override
    public void log(LogEvent event) {
        write(formatter.format(event));
    }

    protected abstract void write(String line);
}

final class ConsoleLogger extends OutputLogger {

    @Override
    protected void write(String line) {
        System.out.println(line);
    }
}

final class FileLogger extends OutputLogger {

    private final Path file;

    FileLogger(Path file) throws IOException {
        this.file = file;
        Files.writeString(
            file,
            "",
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );
    }

    @Override
    protected void write(String line) {
        try (
            var writer = Files.newBufferedWriter(
                file,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            )
        ) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
