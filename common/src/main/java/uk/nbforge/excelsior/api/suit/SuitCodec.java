package uk.nbforge.excelsior.api.suit;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringRepresentable;

public final class SuitCodec {
    public static final Codec<BodyPart> BODY_PART = StringRepresentable.fromEnum(BodyPart::values);

    public static final Codec<SuitArmor> ARMOR = RecordCodecBuilder.create(inst -> inst.group(
                    Codec.INT.optionalFieldOf("durability", SuitArmor.DEFAULT.durability()).forGetter(SuitArmor::durability),
                    Codec.INT.optionalFieldOf("helmet", SuitArmor.DEFAULT.helmet()).forGetter(SuitArmor::helmet),
                    Codec.INT.optionalFieldOf("chestplate", SuitArmor.DEFAULT.chestplate()).forGetter(SuitArmor::chestplate),
                    Codec.INT.optionalFieldOf("leggings", SuitArmor.DEFAULT.leggings()).forGetter(SuitArmor::leggings),
                    Codec.INT.optionalFieldOf("boots", SuitArmor.DEFAULT.boots()).forGetter(SuitArmor::boots))
            .apply(inst, SuitArmor::new));

    public static final Codec<SuitFilePiece> PIECE = RecordCodecBuilder.create(inst -> inst.group(
                    Codec.STRING.optionalFieldOf("texture").forGetter(SuitFilePiece::texture),
                    Codec.STRING.optionalFieldOf("slim").forGetter(SuitFilePiece::slim),
                    BODY_PART.listOf().optionalFieldOf("parts").forGetter(SuitFilePiece::parts))
            .apply(inst, SuitFilePiece::new));

    public static final Codec<SuitFile> FILE = RecordCodecBuilder.create(inst -> inst.group(
                    Codec.STRING.optionalFieldOf("texture").forGetter(SuitFile::texture),
                    Codec.STRING.optionalFieldOf("slim").forGetter(SuitFile::slim),
                    ARMOR.optionalFieldOf("armor", SuitArmor.DEFAULT).forGetter(SuitFile::armor),
                    PIECE.optionalFieldOf("helmet", SuitFilePiece.EMPTY).forGetter(SuitFile::helmet),
                    PIECE.optionalFieldOf("chestplate", SuitFilePiece.EMPTY).forGetter(SuitFile::chestplate),
                    PIECE.optionalFieldOf("leggings", SuitFilePiece.EMPTY).forGetter(SuitFile::leggings),
                    PIECE.optionalFieldOf("boots", SuitFilePiece.EMPTY).forGetter(SuitFile::boots))
            .apply(inst, SuitFile::new));

    private SuitCodec() {}
}
