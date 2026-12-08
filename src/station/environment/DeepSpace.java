package station.environment;

import station.environment.strategy.*;
import station.modules.Module;

public class DeepSpace implements IEnvironment {

    public static final double ENERGY_MODIFIER = 1.5;
    private static final double DAMAGE_MODIFIER = 1.0;

    private final IInteractionStrategy strategy = new DeepSpaceStrategy();

    @Override
    public void applyEffect(Module module) {
        strategy.apply(module);
    }

    public String getName() {
        return "Дальний космос";
    }

    public double getEnergyModifier() {
        return ENERGY_MODIFIER;
    }

    public double getDamageModifier() {
        return DAMAGE_MODIFIER;
    }
}
