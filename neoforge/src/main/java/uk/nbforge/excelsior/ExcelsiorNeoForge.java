package uk.nbforge.excelsior;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import uk.nbforge.excelsior.impl.command.PowerCommands;
import uk.nbforge.excelsior.impl.power.PowerManager;

@Mod(Constants.MOD_ID)
public class ExcelsiorNeoForge {
    public ExcelsiorNeoForge(IEventBus eventBus) {
        CommonClass.init();
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> PowerManager.tick(e.getServer()));
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> PowerCommands.register(e.getDispatcher()));
    }
}
