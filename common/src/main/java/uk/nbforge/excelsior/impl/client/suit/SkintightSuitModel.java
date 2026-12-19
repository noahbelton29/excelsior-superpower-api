package uk.nbforge.excelsior.impl.client.suit;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.HumanoidArm;
import org.jspecify.annotations.Nullable;
import uk.nbforge.excelsior.api.suit.BodyPart;

// visibility goes in the Pass, setupAnim runs right before drawing and would wipe anything set on the model
public final class SkintightSuitModel extends Model<SkintightSuitModel.Pass> {
    public record Pass(AvatarRenderState avatar, int mask, @Nullable HumanoidArm firstPersonArm) {}

    private static final BodyPart[] PARTS = BodyPart.all();

    private final PlayerModel player;
    private final boolean slim;

    public SkintightSuitModel(PlayerModel player, boolean slim) {
        super(player.root(), RenderTypes::entityCutout);
        this.player = player;
        this.slim = slim;
    }

    public boolean slim() {
        return slim;
    }

    @Override
    public void setupAnim(Pass pass) {
        pose(pass);
        for (BodyPart part : PARTS) {
            show(part, pass.mask());
        }
    }

    private void pose(Pass pass) {
        if (pass.firstPersonArm() == null) {
            player.setupAnim(pass.avatar());
            return;
        }
        resetPose();
        player.leftArm.zRot = -0.1F;
        player.rightArm.zRot = 0.1F;
    }

    private void show(BodyPart bodyPart, int mask) {
        ModelPart part = part(player, bodyPart);
        if (bodyPart.isOuter()) {
            part.visible = bodyPart.in(mask);
            part.skipDraw = false;
            return;
        }
        part.visible = bodyPart.in(mask) || bodyPart.outer().in(mask);
        part.skipDraw = !bodyPart.in(mask);
    }

    public static void hide(PlayerModel model, int mask) {
        for (BodyPart part : PARTS) {
            if (part.in(mask)) part(model, part).visible = false;
        }
    }

    public static ModelPart part(PlayerModel model, BodyPart part) {
        return switch (part) {
            case HEAD -> model.head;
            case HAT -> model.hat;
            case BODY -> model.body;
            case JACKET -> model.jacket;
            case RIGHT_ARM -> model.rightArm;
            case RIGHT_SLEEVE -> model.rightSleeve;
            case LEFT_ARM -> model.leftArm;
            case LEFT_SLEEVE -> model.leftSleeve;
            case RIGHT_LEG -> model.rightLeg;
            case RIGHT_PANTS -> model.rightPants;
            case LEFT_LEG -> model.leftLeg;
            case LEFT_PANTS -> model.leftPants;
        };
    }
}
