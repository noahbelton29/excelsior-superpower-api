package uk.nbforge.excelsior.mixin.suit;

import org.jspecify.annotations.Nullable;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import uk.nbforge.excelsior.impl.client.suit.SkintightAccess;
import uk.nbforge.excelsior.impl.client.suit.SkintightRenderData;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements SkintightAccess.State {
    @Unique
    private @Nullable SkintightRenderData excelsior$suitData;

    @Override
    public @Nullable SkintightRenderData excelsior$getSuitData() {
        return excelsior$suitData;
    }

    @Override
    public void excelsior$setSuitData(@Nullable SkintightRenderData data) {
        excelsior$suitData = data;
    }
}
