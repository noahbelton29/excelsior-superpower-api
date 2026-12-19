package uk.nbforge.excelsior.api.suit;

import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public enum BodyPart implements StringRepresentable {
    HEAD(null),
    HAT(HEAD),
    BODY(null),
    JACKET(BODY),
    RIGHT_ARM(null),
    RIGHT_SLEEVE(RIGHT_ARM),
    LEFT_ARM(null),
    LEFT_SLEEVE(LEFT_ARM),
    RIGHT_LEG(null),
    RIGHT_PANTS(RIGHT_LEG),
    LEFT_LEG(null),
    LEFT_PANTS(LEFT_LEG);

    private static final BodyPart[] VALUES = values();

    private final @Nullable BodyPart base;

    BodyPart(@Nullable BodyPart base) {
        this.base = base;
    }

    public boolean isOuter() {
        return base != null;
    }

    public BodyPart base() {
        return base == null ? this : base;
    }

    public BodyPart outer() {
        // don't reorder the enum, every outer part has to come right after its base part
        return base == null ? VALUES[ordinal() + 1] : this;
    }

    public int bit() {
        return 1 << ordinal();
    }

    public boolean in(int mask) {
        return (mask & bit()) != 0;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static int mask(BodyPart... parts) {
        return Arrays.stream(parts).mapToInt(BodyPart::bit).reduce(0, (a, b) -> a | b);
    }

    public static int mask(List<BodyPart> parts) {
        return mask(parts.toArray(BodyPart[]::new));
    }

    public static BodyPart[] all() {
        return VALUES.clone();
    }

    public static final int HEAD_PARTS = mask(HEAD, HAT);
    public static final int CHEST_PARTS = mask(BODY, JACKET, RIGHT_ARM, RIGHT_SLEEVE, LEFT_ARM, LEFT_SLEEVE);
    public static final int LEG_PARTS = mask(RIGHT_LEG, RIGHT_PANTS, LEFT_LEG, LEFT_PANTS);
}
