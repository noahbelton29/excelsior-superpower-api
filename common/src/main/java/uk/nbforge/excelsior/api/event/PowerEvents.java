package uk.nbforge.excelsior.api.event;

import net.minecraft.server.level.ServerPlayer;
import uk.nbforge.excelsior.api.power.Superpower;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class PowerEvents {
    private PowerEvents() {}

    @FunctionalInterface
    public interface BeforeActivate {
        boolean allow(ServerPlayer player, Superpower power);
    }

    @FunctionalInterface
    public interface AfterActivate {
        void run(ServerPlayer player, Superpower power);
    }

    private static final List<BeforeActivate> BEFORE = new CopyOnWriteArrayList<>();
    private static final List<AfterActivate> AFTER = new CopyOnWriteArrayList<>();

    public static void onBeforeActivate(BeforeActivate listener) {
        BEFORE.add(listener);
    }

    public static void onAfterActivate(AfterActivate listener) {
        AFTER.add(listener);
    }

    public static boolean fireBeforeActivate(ServerPlayer player, Superpower power) {
        for (BeforeActivate l : BEFORE) {
            if (!l.allow(player, power)) return false;
        }
        return true;
    }

    public static void fireAfterActivate(ServerPlayer player, Superpower power) {
        for (AfterActivate l : AFTER) l.run(player, power);
    }
}
