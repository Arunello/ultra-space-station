package station.objects.strategy;

import station.core.CommandCenter;
import station.modules.Module;

public interface IExternalObjectStrategy {
    String apply(CommandCenter commandCenter, Module module);
}
