package uk.nbforge.excelsior;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class ExcelsiorNeoForge {
    public ExcelsiorNeoForge(IEventBus eventBus) {
        CommonClass.init();
    }
}