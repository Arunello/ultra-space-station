package station.environment.strategy;

import station.environment.EarthOrbit;
import station.modules.Module;
import station.modules.ResearchModule;

public class EarthOrbitStrategy implements IInteractionStrategy {

    @Override
    public void apply(Module module) {
        if (module instanceof ResearchModule lab) {
            lab.setActivationBlocked(false);
        }
        module.setEnergyModifier(EarthOrbit.ENERGY_MODIFIER);
        module.getLogger().info(
            "ENV",
            "EarthOrbit: " + module.getName() + " работает в штатном режиме"
        );
    }
}
