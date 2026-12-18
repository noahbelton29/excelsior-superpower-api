package uk.nbforge.excelsior.api.power;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import uk.nbforge.excelsior.api.hero.HeroClass;
import uk.nbforge.excelsior.impl.power.PowerManager;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public final class PowerApi {
    private PowerApi() {}

    public static void register(Superpower power) {
        PowerManager.register(power);
    }

    public static Optional<Superpower> get(Identifier id) {
        return PowerManager.get(id);
    }

    public static Collection<Superpower> all() {
        return PowerManager.all();
    }

    public static void registerClass(HeroClass heroClass) {
        PowerManager.registerClass(heroClass);
    }

    public static Optional<HeroClass> getClass(Identifier id) {
        return PowerManager.getClass(id);
    }

    public static Collection<HeroClass> allClasses() {
        return PowerManager.allClasses();
    }

    public static boolean setHeroClass(ServerPlayer player, Identifier classId) {
        return PowerManager.setHeroClass(player, classId);
    }

    public static boolean clearHeroClass(ServerPlayer player) {
        return PowerManager.clearHeroClass(player);
    }

    public static Optional<HeroClass> getHeroClass(ServerPlayer player) {
        return PowerManager.getHeroClass(player);
    }

    public static boolean grant(ServerPlayer player, Identifier id) {
        return PowerManager.grant(player, id);
    }

    public static boolean revoke(ServerPlayer player, Identifier id) {
        return PowerManager.revoke(player, id);
    }

    public static boolean has(ServerPlayer player, Identifier id) {
        return PowerManager.has(player, id);
    }

    public static Set<Identifier> getPowers(ServerPlayer player) {
        return PowerManager.getPowers(player);
    }

    public static boolean activate(ServerPlayer player, Identifier id) {
        return PowerManager.activate(player, id);
    }

    public static int getCooldown(ServerPlayer player, Identifier id) {
        return PowerManager.getCooldown(player, id);
    }
}
