package uk.nbforge.excelsior;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import uk.nbforge.excelsior.impl.command.PowerCommands;
import uk.nbforge.excelsior.impl.power.PowerManager;

public class ExcelsiorFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        CommonClass.init();
        ServerTickEvents.END_SERVER_TICK.register(PowerManager::tick);
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> PowerCommands.register(dispatcher));
    }
}
