package uk.nbforge.excelsior.mixin.suit;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.nbforge.excelsior.api.suit.BodyPart;
import uk.nbforge.excelsior.impl.client.suit.SkintightAccess;
import uk.nbforge.excelsior.impl.client.suit.SkintightRenderData;
import uk.nbforge.excelsior.impl.client.suit.SkintightSuitModel;

@Mixin(PlayerModel.class)
public class PlayerModelMixin implements SkintightAccess.SkinModel {
    @Unique
    private boolean excelsior$skinModel;
    @Unique
    private boolean excelsior$hidHead;

    @Override
    public void excelsior$markAsSkinModel() {
        excelsior$skinModel = true;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void excelsior$hideSuitParts(AvatarRenderState state, CallbackInfo ci) {
        if (!excelsior$skinModel) return;
        PlayerModel self = (PlayerModel) (Object) this;

        // vanilla never turns the head back on, so undo our own hiding
        if (excelsior$hidHead) self.head.visible = true;
        excelsior$hidHead = false;

        if (state.isSpectator) return;
        if (state.isInvisible) return;

        SkintightRenderData data = SkintightAccess.data(state);
        if (data == null) return;

        SkintightSuitModel.hide(self, data.coveredMask());
        excelsior$hidHead = BodyPart.HEAD.in(data.coveredMask());
    }
}
