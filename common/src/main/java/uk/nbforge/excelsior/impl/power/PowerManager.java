package uk.nbforge.excelsior.impl.power;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import uk.nbforge.excelsior.Constants;
import uk.nbforge.excelsior.api.event.PowerEvents;
import uk.nbforge.excelsior.api.hero.HeroClass;
import uk.nbforge.excelsior.api.power.PowerContext;
import uk.nbforge.excelsior.api.power.Superpower;

import java.util.*;

// TODO save player data with the player, it only lives in memory right now
public final class PowerManager {
    private static final Map<Identifier, Superpower> POWERS = new LinkedHashMap<>();
    private static final Map<Identifier, HeroClass> CLASSES = new LinkedHashMap<>();
    private static final Map<UUID, PlayerPowerData> DATA = new HashMap<>();

    private PowerManager() {}

    public static void register(Superpower power) {
        Identifier id = power.id();
        if (POWERS.putIfAbsent(id, power) != null) {
            throw new IllegalStateException("Power already registered: " + id);
        }
        Constants.LOG.debug("Registered power {}", id);
    }

    public static Optional<Superpower> get(Identifier id) {
        return Optional.ofNullable(POWERS.get(id));
    }

    public static Collection<Superpower> all() {
        return Collections.unmodifiableCollection(POWERS.values());
    }

    public static void registerClass(HeroClass heroClass) {
        if (CLASSES.putIfAbsent(heroClass.id(), heroClass) != null) {
            throw new IllegalStateException("Hero class already registered: " + heroClass.id());
        }
        Constants.LOG.debug("Registered hero class {}", heroClass.id());
    }

    public static Optional<HeroClass> getClass(Identifier id) {
        return Optional.ofNullable(CLASSES.get(id));
    }

    public static Collection<HeroClass> allClasses() {
        return Collections.unmodifiableCollection(CLASSES.values());
    }

    private static PlayerPowerData data(ServerPlayer player) {
        return DATA.computeIfAbsent(player.getUUID(), u -> new PlayerPowerData());
    }

    private static Set<Identifier> owned(PlayerPowerData d) {
        Set<Identifier> result = new LinkedHashSet<>(d.powers);
        if (d.heroClass != null) {
            HeroClass c = CLASSES.get(d.heroClass);
            if (c != null) result.addAll(c.powers());
        }
        return result;
    }

    private static void applyChange(ServerPlayer player, PlayerPowerData d, Runnable mutation) {
        Set<Identifier> before = owned(d);
        mutation.run();
        Set<Identifier> after = owned(d);

        PowerContext ctx = new PowerContext(player);
        for (Identifier id : before) {
            if (after.contains(id)) continue;
            d.cooldowns.remove(id);
            Superpower p = POWERS.get(id);
            if (p != null) p.onRevoke(ctx);
        }
        for (Identifier id : after) {
            if (before.contains(id)) continue;
            Superpower p = POWERS.get(id);
            if (p != null) p.onGrant(ctx);
        }
    }

    public static boolean grant(ServerPlayer player, Identifier id) {
        PlayerPowerData d = data(player);
        if (!POWERS.containsKey(id) || d.powers.contains(id)) return false;
        applyChange(player, d, () -> d.powers.add(id));
        return true;
    }

    public static boolean revoke(ServerPlayer player, Identifier id) {
        PlayerPowerData d = data(player);
        if (!d.powers.contains(id)) return false;
        applyChange(player, d, () -> d.powers.remove(id));
        return true;
    }

    public static boolean has(ServerPlayer player, Identifier id) {
        return owned(data(player)).contains(id);
    }

    public static Set<Identifier> getPowers(ServerPlayer player) {
        return Collections.unmodifiableSet(owned(data(player)));
    }

    public static int getCooldown(ServerPlayer player, Identifier id) {
        return data(player).cooldowns.getOrDefault(id, 0);
    }

    public static boolean setHeroClass(ServerPlayer player, Identifier classId) {
        PlayerPowerData d = data(player);
        if (!CLASSES.containsKey(classId)) return false;
        applyChange(player, d, () -> d.heroClass = classId);
        return true;
    }

    public static boolean clearHeroClass(ServerPlayer player) {
        PlayerPowerData d = data(player);
        if (d.heroClass == null) return false;
        applyChange(player, d, () -> d.heroClass = null);
        return true;
    }

    public static Optional<HeroClass> getHeroClass(ServerPlayer player) {
        Identifier id = data(player).heroClass;
        return id == null ? Optional.empty() : Optional.ofNullable(CLASSES.get(id));
    }

    public static boolean activate(ServerPlayer player, Identifier id) {
        Superpower power = POWERS.get(id);
        PlayerPowerData d = data(player);
        if (power == null || power.isPassive()) return false;
        if (!owned(d).contains(id)) return false;
        if (d.cooldowns.getOrDefault(id, 0) > 0) return false;
        if (!PowerEvents.fireBeforeActivate(player, power)) return false;

        power.onActivate(new PowerContext(player));
        if (power.cooldownTicks() > 0) d.cooldowns.put(id, power.cooldownTicks());
        PowerEvents.fireAfterActivate(player, power);
        return true;
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PlayerPowerData d = DATA.get(player.getUUID());
            if (d == null) continue;

            d.cooldowns.replaceAll((k, v) -> v - 1);
            d.cooldowns.values().removeIf(v -> v <= 0);

            PowerContext ctx = new PowerContext(player);
            for (Identifier id : owned(d)) {
                Superpower power = POWERS.get(id);
                if (power != null) power.onTick(ctx);
            }
        }
    }
}
