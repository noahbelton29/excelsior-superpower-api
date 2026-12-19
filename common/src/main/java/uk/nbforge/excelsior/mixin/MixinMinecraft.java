package uk.nbforge.excelsior.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.nbforge.excelsior.impl.client.suit.SuitLooks;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    @Shadow
    @Final
    private ReloadableResourceManager resourceManager;

    // neoforge deprecates this for its own event but it works the same on both loaders
    @SuppressWarnings("deprecation")
    @Inject(method = "<init>", at = @At("TAIL"))
    private void excelsior$registerReloadListeners(CallbackInfo ci) {
        resourceManager.registerReloadListener(SuitLooks.INSTANCE);
    }
}
