package uk.nbforge.excelsior.impl.client.suit;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;
import uk.nbforge.excelsior.api.suit.BodyPart;
import uk.nbforge.excelsior.api.suit.SkintightSuits;

import java.util.ArrayList;
import java.util.List;

public record SkintightRenderData(int coveredMask, int underlayMask, List<SuitPiece> pieces) {
    private static final List<EquipmentSlot> DRAW_ORDER =
            List.of(EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.CHEST, EquipmentSlot.HEAD);

    public static @Nullable SkintightRenderData compute(LivingEntity entity, AvatarRenderState state) {
        List<SuitPiece> pieces = wornPieces(entity);
        if (pieces.isEmpty()) return null;

        int covered = 0;
        for (SuitPiece piece : pieces) {
            covered |= piece.partMask();
        }

        int underlay = 0;
        for (BodyPart part : BodyPart.all()) {
            if (needsSkinUnderneath(part, covered, state)) underlay |= part.bit();
        }

        return new SkintightRenderData(covered, underlay, pieces);
    }

    private static List<SuitPiece> wornPieces(LivingEntity entity) {
        List<SuitPiece> pieces = new ArrayList<>();
        for (EquipmentSlot slot : DRAW_ORDER) {
            SkintightSuits.getWornSuit(entity.getItemBySlot(slot), slot)
                    .ifPresent(suit -> pieces.add(SuitLooks.piece(suit, slot)));
        }
        return pieces;
    }

    private static boolean needsSkinUnderneath(BodyPart part, int covered, AvatarRenderState state) {
        if (!part.isOuter()) return part.in(covered);
        if (part.in(covered)) return false;

        return part.base().in(covered) && skinShows(state, part);
    }

    private static boolean skinShows(AvatarRenderState state, BodyPart part) {
        return switch (part) {
            case HAT -> state.showHat;
            case JACKET -> state.showJacket;
            case RIGHT_SLEEVE -> state.showRightSleeve;
            case LEFT_SLEEVE -> state.showLeftSleeve;
            case RIGHT_PANTS -> state.showRightPants;
            case LEFT_PANTS -> state.showLeftPants;
            default -> true;
        };
    }
}
