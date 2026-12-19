package uk.nbforge.excelsior.mixin.suit;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.nbforge.excelsior.api.suit.SkintightSuits;

// stops vanilla drawing suit helmets as a block on your head like a pumpkin
@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void excelsior$hideSuitHelmetItem(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        var helmet = entity.getItemBySlot(EquipmentSlot.HEAD).getItem();
        if (SkintightSuits.getSuit(helmet).isEmpty()) return;

        state.headItem.clear();
    }
}
