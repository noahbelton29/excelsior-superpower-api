package uk.nbforge.excelsior.api.suit;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.world.item.equipment.ArmorType;

import java.io.Reader;
import java.util.Optional;

public record SuitFile(Optional<String> texture, Optional<String> slim, SuitArmor armor,
                       SuitFilePiece helmet, SuitFilePiece chestplate, SuitFilePiece leggings, SuitFilePiece boots) {
    public static final SuitFile EMPTY = new SuitFile(Optional.empty(), Optional.empty(), SuitArmor.DEFAULT,
            SuitFilePiece.EMPTY, SuitFilePiece.EMPTY, SuitFilePiece.EMPTY, SuitFilePiece.EMPTY);

    public static SuitFile parse(Reader json) {
        return SuitCodec.FILE.parse(JsonOps.INSTANCE, JsonParser.parseReader(json))
                .getOrThrow(error -> new IllegalArgumentException("Bad suit file: " + error));
    }

    public SuitFile withTexture(String texture) {
        return new SuitFile(Optional.of(texture), slim, armor, helmet, chestplate, leggings, boots);
    }

    public SuitFile withSlim(String slim) {
        return new SuitFile(texture, Optional.of(slim), armor, helmet, chestplate, leggings, boots);
    }

    public SuitFile withArmor(int durability, int helmet, int chestplate, int leggings, int boots) {
        var armor = new SuitArmor(durability, helmet, chestplate, leggings, boots);
        return new SuitFile(texture, slim, armor, this.helmet, this.chestplate, this.leggings, this.boots);
    }

    public SuitFile withHelmet(SuitFilePiece helmet) {
        return new SuitFile(texture, slim, armor, helmet, chestplate, leggings, boots);
    }

    public SuitFile withChestplate(SuitFilePiece chestplate) {
        return new SuitFile(texture, slim, armor, helmet, chestplate, leggings, boots);
    }

    public SuitFile withLeggings(SuitFilePiece leggings) {
        return new SuitFile(texture, slim, armor, helmet, chestplate, leggings, boots);
    }

    public SuitFile withBoots(SuitFilePiece boots) {
        return new SuitFile(texture, slim, armor, helmet, chestplate, leggings, boots);
    }

    public SuitFilePiece piece(ArmorType type) {
        return switch (type) {
            case HELMET -> helmet;
            case CHESTPLATE -> chestplate;
            case LEGGINGS -> leggings;
            default -> boots;
        };
    }
}
