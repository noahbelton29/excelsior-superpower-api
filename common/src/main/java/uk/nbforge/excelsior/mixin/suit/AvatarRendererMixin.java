package uk.nbforge.excelsior.mixin.suit;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.nbforge.excelsior.impl.client.suit.SkintightAccess;
import uk.nbforge.excelsior.impl.client.suit.SkintightRenderData;
import uk.nbforge.excelsior.impl.client.suit.SkintightSuitLayer;
import uk.nbforge.excelsior.impl.client.suit.SkintightSuitModel;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin implements SkintightAccess.Renderer {
    @Unique
    private @Nullable SkintightSuitModel excelsior$suitModel;

    @Override
    public @Nullable SkintightSuitModel excelsior$getSuitModel() {
        return excelsior$suitModel;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void excelsior$addSuitLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        AvatarRenderer<?> self = (AvatarRenderer<?>) (Object) this;
        ((SkintightAccess.SkinModel) self.getModel()).excelsior$markAsSkinModel();

        PlayerModel ownModel = new PlayerModel(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
        SkintightSuitModel suitModel = new SkintightSuitModel(ownModel, slim);
        excelsior$suitModel = suitModel;
        ((LivingEntityRendererInvoker) self).excelsior$addLayer(new SkintightSuitLayer(self, suitModel));
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void excelsior$extractSuit(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        ((SkintightAccess.State) state).excelsior$setSuitData(SkintightRenderData.compute(entity, state));
    }
}
