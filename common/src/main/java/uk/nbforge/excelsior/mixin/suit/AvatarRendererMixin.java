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
import uk.nbforge.excelsior.impl.client.suit.SuitAccess;
import uk.nbforge.excelsior.impl.client.suit.SuitRenderData;
import uk.nbforge.excelsior.impl.client.suit.SuitLayer;
import uk.nbforge.excelsior.impl.client.suit.SuitModel;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin implements SuitAccess.Renderer {
    @Unique
    private @Nullable SuitModel excelsior$suitModel;

    @Override
    public @Nullable SuitModel excelsior$getSuitModel() {
        return excelsior$suitModel;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void excelsior$addSuitLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        AvatarRenderer<?> self = (AvatarRenderer<?>) (Object) this;
        ((SuitAccess.SkinModel) self.getModel()).excelsior$markAsSkinModel();

        PlayerModel ownModel = new PlayerModel(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
        SuitModel suitModel = new SuitModel(ownModel, slim);
        excelsior$suitModel = suitModel;
        ((LivingEntityRendererInvoker) self).excelsior$addLayer(new SuitLayer(self, suitModel));
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void excelsior$extractSuit(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        ((SuitAccess.State) state).excelsior$setSuitData(SuitRenderData.compute(entity, state));
    }
}
