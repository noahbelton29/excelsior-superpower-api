package uk.nbforge.excelsior.api.power;

import net.minecraft.resources.Identifier;

public interface Superpower {
    Identifier id();

    default boolean isPassive() {
        return false;
    }

    default void onActivate(PowerContext ctx) {}

    default int cooldownTicks() {
        return 0;
    }

    default void onTick(PowerContext ctx) {}

    default void onGrant(PowerContext ctx) {}

    default void onRevoke(PowerContext ctx) {}
}
