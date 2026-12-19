package uk.nbforge.excelsior.impl.client.suit;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.ArmorType;
import uk.nbforge.excelsior.Constants;
import uk.nbforge.excelsior.api.suit.BodyPart;
import uk.nbforge.excelsior.api.suit.SkintightSuit;
import uk.nbforge.excelsior.api.suit.SuitFile;
import uk.nbforge.excelsior.api.suit.SuitFilePiece;

import java.io.Reader;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class SuitLooks implements ResourceManagerReloadListener {
    public static final SuitLooks INSTANCE = new SuitLooks();

    private final Map<Identifier, Map<EquipmentSlot, SuitPiece>> looks = new ConcurrentHashMap<>();

    private SuitLooks() {}

    public static SuitPiece piece(SkintightSuit suit, EquipmentSlot slot) {
        return INSTANCE.looks.computeIfAbsent(suit.id(), SuitLooks::load).get(slot);
    }

    @Override
    public void onResourceManagerReload(ResourceManager resources) {
        looks.clear();
    }

    private static Map<EquipmentSlot, SuitPiece> load(Identifier suitId) {
        ResourceManager resources = Minecraft.getInstance().getResourceManager();
        SuitFile file = readFile(resources, suitId);

        Map<EquipmentSlot, SuitPiece> pieces = new EnumMap<>(EquipmentSlot.class);
        for (ArmorType type : SkintightSuit.ARMOR_TYPES) {
            pieces.put(type.getSlot(), new PieceResolver(resources, suitId, file).resolve(type));
        }
        return pieces;
    }

    private static SuitFile readFile(ResourceManager resources, Identifier suitId) {
        Identifier path = suitId.withPath(name -> "suits/" + name + ".json");
        Optional<Resource> resource = resources.getResource(path);
        if (resource.isEmpty()) return SuitFile.EMPTY;

        try (Reader reader = resource.get().openAsReader()) {
            return SuitFile.parse(reader);
        } catch (Exception e) {
            Constants.LOG.error("Suit file {} is broken, using the defaults", path, e);
            return SuitFile.EMPTY;
        }
    }

    private record PieceResolver(ResourceManager resources, Identifier suitId, SuitFile file) {
        SuitPiece resolve(ArmorType type) {
            SuitFilePiece piece = file.piece(type);
            int parts = piece.parts().map(BodyPart::mask).orElse(defaultParts(type));

            String wide = piece.texture().orElse(file.texture().orElse(suitName() + "_wide"));
            String slim = piece.slim().orElse(piece.texture().orElse(file.slim().orElse(suitName() + "_slim")));
            return withFallbacks(texture(wide), texture(slim), parts);
        }

        private SuitPiece withFallbacks(Identifier wide, Identifier slim, int parts) {
            if (!exists(slim)) return new SuitPiece(wide, wide, parts);
            if (!exists(wide)) return new SuitPiece(slim, slim, parts);
            return new SuitPiece(wide, slim, parts);
        }

        private Identifier texture(String name) {
            if (name.contains(":")) return Identifier.parse(name);
            return suitId.withPath("textures/entity/suit/" + name + ".png");
        }

        private boolean exists(Identifier texture) {
            return resources.getResource(texture).isPresent();
        }

        private String suitName() {
            return suitId.getPath();
        }

        private static int defaultParts(ArmorType type) {
            return switch (type) {
                case HELMET -> BodyPart.HEAD_PARTS;
                case CHESTPLATE -> BodyPart.CHEST_PARTS;
                default -> BodyPart.LEG_PARTS;
            };
        }
    }
}
