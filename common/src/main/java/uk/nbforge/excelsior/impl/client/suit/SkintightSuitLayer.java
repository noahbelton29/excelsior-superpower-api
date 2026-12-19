package uk.nbforge.excelsior.impl.client.suit;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import org.jspecify.annotations.Nullable;
import uk.nbforge.excelsior.api.suit.BodyPart;

// don't switch to translucent, cutout always draws first so the skin would paint over the suit
public final class SkintightSuitLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private final SkintightSuitModel model;

    public SkintightSuitLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, SkintightSuitModel model) {
        super(parent);
        this.model = model;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light,
                       AvatarRenderState state, float yRot, float xRot) {
        SkintightRenderData data = SkintightAccess.data(state);
        if (data == null || state.isInvisible) return;

        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        Drawer drawer = new Drawer(model, collector, poseStack, state, null, light, overlay, state.outlineColor);

        drawer.draw(data.underlayMask(), skin(state));
        for (SuitPiece piece : data.pieces()) {
            drawer.draw(piece.partMask(), piece.texture(model.slim()));
        }
    }

    public static boolean submitFirstPersonArm(SkintightSuitModel model, PoseStack poseStack, SubmitNodeCollector collector,
                                               int light, HumanoidArm arm, AvatarRenderState state) {
        SkintightRenderData data = SkintightAccess.data(state);
        if (data == null) return false;

        BodyPart armPart = arm == HumanoidArm.RIGHT ? BodyPart.RIGHT_ARM : BodyPart.LEFT_ARM;
        int armMask = armPart.bit() | armPart.outer().bit();
        if ((data.coveredMask() & armMask) == 0) return false;

        Drawer drawer = new Drawer(model, collector, poseStack, state, arm, light, OverlayTexture.NO_OVERLAY, 0);

        drawer.draw(armPart.bit() | (data.underlayMask() & armMask), skin(state));
        for (SuitPiece piece : data.pieces()) {
            drawer.draw(piece.partMask() & armMask, piece.texture(model.slim()));
        }
        return true;
    }

    private static Identifier skin(AvatarRenderState state) {
        return state.skin.body().texturePath();
    }

    private static final class Drawer {
        private final SkintightSuitModel model;
        private final SubmitNodeCollector collector;
        private final PoseStack poseStack;
        private final AvatarRenderState state;
        private final @Nullable HumanoidArm firstPersonArm;
        private final int light;
        private final int overlay;
        private final int outline;
        private int order = 1;

        Drawer(SkintightSuitModel model, SubmitNodeCollector collector, PoseStack poseStack, AvatarRenderState state,
               @Nullable HumanoidArm firstPersonArm, int light, int overlay, int outline) {
            this.model = model;
            this.collector = collector;
            this.poseStack = poseStack;
            this.state = state;
            this.firstPersonArm = firstPersonArm;
            this.light = light;
            this.overlay = overlay;
            this.outline = outline;
        }

        void draw(int mask, Identifier texture) {
            if (mask == 0) return;

            var pass = new SkintightSuitModel.Pass(state, mask, firstPersonArm);
            collector.order(order++).submitModel(model, pass, poseStack, RenderTypes.entityCutout(texture),
                    light, overlay, -1, null, outline);
        }
    }
}
