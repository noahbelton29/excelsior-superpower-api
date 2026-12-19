package uk.nbforge.excelsior.mixin.suit;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.nbforge.excelsior.impl.client.suit.SkintightAccess;
import uk.nbforge.excelsior.impl.client.suit.SkintightSuitLayer;
import uk.nbforge.excelsior.impl.client.suit.SkintightSuitModel;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsAndItemsRendererMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "submitPlayerHand", at = @At("HEAD"), cancellable = true)
    private void excelsior$submitSuitHand(PoseStack poseStack, SubmitNodeCollector collector, int light,
                                          HumanoidArm arm, PlayerRenderState playerState, CallbackInfo ci) {
        AvatarRenderState state = playerState.avatarRenderState;
        if (state == null) return;

        AvatarRenderer<?> renderer = minecraft.getEntityRenderDispatcher().getRenderer(state);
        SkintightSuitModel model = ((SkintightAccess.Renderer) renderer).excelsior$getSuitModel();
        if (model == null) return;

        if (!SkintightSuitLayer.submitFirstPersonArm(model, poseStack, collector, light, arm, state)) return;
        ci.cancel();
    }
}
