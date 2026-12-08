package station.control;

import java.util.List;

public abstract class Handler {
    protected final StationFacade facade;
    private final String keyword;
    private final String usage;
    private final String description;
    private final int minArgs;
    private final int maxArgs;
    private Handler next;

    protected Handler(StationFacade facade, String usage, String description, int minArgs, int maxArgs) {
        this.facade = facade;
        this.keyword = usage.split(" ")[0];
        this.usage = usage;
        this.description = description;
        this.minArgs = minArgs;
        this.maxArgs = maxArgs;
    }

    public Handler setNext(Handler handler) {
        next = handler;
        return handler;
    }

    private boolean accepts(String command) {
        return keyword.equals(command);
    }

    public String handle(List<String> words) {
        if (accepts(words.get(0))) {
            int count = words.size() - 1;
            if (count < minArgs || count > maxArgs) throw syntaxError();
            return process(words.subList(1, words.size()));
        }
        if (next != null) return next.handle(words);
        throw new IllegalArgumentException("Неизвестная команда. Введите help");
    }

    protected abstract String process(List<String> arguments);

    protected int number(List<String> arguments, int index) {
        try {
            return Integer.parseInt(arguments.get(index));
        } catch (NumberFormatException e) {
            throw syntaxError();
        }
    }

    private IllegalArgumentException syntaxError() {
        return new IllegalArgumentException(usage + " — " + description);
    }

    public String help() {
        String line = usage + " — " + description;
        return next == null ? line : line + "\n" + next.help();
    }
}

final class ActivateHandler extends Handler {
    ActivateHandler(StationFacade facade) {
        super(facade, "activate <номер>", "Включить модуль.", 1, 1);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.activateModule(number(arguments, 0));
    }
}

final class DeactivateHandler extends Handler {
    DeactivateHandler(StationFacade facade) {
        super(facade, "deactivate <номер>", "Выключить модуль.", 1, 1);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.deactivateModule(number(arguments, 0));
    }
}

final class MoveHandler extends Handler {
    MoveHandler(StationFacade facade) {
        super(facade, "move <номер> <новая позиция>", "Переставить модуль в списке. Укажите два номера.", 2, 2);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.moveModule(number(arguments, 0), number(arguments, 1));
    }
}

final class RepairHandler extends Handler {
    RepairHandler(StationFacade facade) {
        super(facade, "repair <номер>", "Потратить энергию станции на восстановление прочности.", 1, 1);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.repairModule(number(arguments, 0));
    }
}

final class DamageHandler extends Handler {
    DamageHandler(StationFacade facade) {
        super(facade, "damage <номер>", "Нанести 10 единиц урона.", 1, 1);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.damageModule(number(arguments, 0));
    }
}

final class EnergyHandler extends Handler {
    EnergyHandler(StationFacade facade) {
        super(facade, "energy <номер> <процент>", "Передать модулю указанный процент текущего запаса энергии станции (0–100).", 2, 2);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.distributeEnergy(number(arguments, 0), number(arguments, 1));
    }
}

final class ResearchHandler extends Handler {
    ResearchHandler(StationFacade facade) {
        super(facade, "research <номер>", "Выполнить исследование в лаборатории.", 1, 1);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.startResearch(number(arguments, 0));
    }
}

final class BuildHandler extends Handler {
    BuildHandler(StationFacade facade) {
        super(facade, "build <тип> \"имя\"", "построить модуль. Типы: crew, medical, solar, reactor, biology, physics.", 2, 2);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.buildModule(arguments.get(0), arguments.get(1));
    }
}

final class StepHandler extends Handler {
    StepHandler(StationFacade facade) {
        super(facade, "step", "Провести смену и показать выработку энергии и расход ресурсов.", 0, 0);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.step();
    }
}

final class EnvironmentHandler extends Handler {
    EnvironmentHandler(StationFacade facade) {
        super(facade, "env <orbit|deep|asteroids>", "Сменить окружение станции.", 1, 1);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.changeEnvironment(arguments.get(0));
    }
}

final class EventHandler extends Handler {
    EventHandler(StationFacade facade) {
        super(facade, "event <тип> [номер]", "solar, meteor, anomaly — воздействие на модуль; cargo — груз для станции.", 1, 2);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.triggerEvent(arguments.get(0), arguments.size() == 2 ? number(arguments, 1) : null);
    }
}

final class StatusHandler extends Handler {
    StatusHandler(StationFacade facade) {
        super(facade, "status [номер]", "Показать станцию и список модулей. С номером — подробности о модуле.", 0, 1);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.getStatus(arguments.isEmpty() ? null : number(arguments, 0));
    }
}

final class SetLoggerHandler extends Handler {
    SetLoggerHandler(StationFacade facade) {
        super(facade, "set_logger <console|file|null> [путь]", "Выбрать вывод журнала. Для file укажите путь.", 1, 2);
    }

    @Override
    protected String process(List<String> arguments) {
        String file = arguments.size() == 2 ? arguments.get(1) : null;
        return facade.setLogger(arguments.get(0), file);
    }
}

final class SetFormatHandler extends Handler {
    SetFormatHandler(StationFacade facade) {
        super(facade, "set_format <text|json|csv>", "Выбрать формат журнала.", 1, 1);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.setFormat(arguments.get(0));
    }
}

final class HelpHandler extends Handler {
    HelpHandler(StationFacade facade) {
        super(facade, "help", "Показать команды.", 0, 0);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.help();
    }
}

final class UndoHandler extends Handler {
    UndoHandler(StationFacade facade) {
        super(facade, "undo", "Отменить последнее изменение станции.", 0, 0);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.undo();
    }
}

final class ExitHandler extends Handler {
    ExitHandler(StationFacade facade) {
        super(facade, "exit", "Завершить работу.", 0, 0);
    }

    @Override
    protected String process(List<String> arguments) {
        return facade.exit();
    }
}
