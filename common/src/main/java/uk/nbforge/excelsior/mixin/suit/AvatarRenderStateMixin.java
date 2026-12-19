package uk.nbforge.excelsior.mixin.suit;

import org.jspecify.annotations.Nullable;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import uk.nbforge.excelsior.impl.client.suit.SuitAccess;
import uk.nbforge.excelsior.impl.client.suit.SuitRenderData;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements SuitAccess.State {
    @Unique
    private @Nullable SuitRenderData excelsior$suitData;

    @Override
    public @Nullable SuitRenderData excelsior$getSuitData() {
        return excelsior$suitData;
    }

    @Override
    public void excelsior$setSuitData(@Nullable SuitRenderData data) {
        excelsior$suitData = data;
    }
}
