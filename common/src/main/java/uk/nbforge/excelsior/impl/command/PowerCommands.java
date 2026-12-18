package uk.nbforge.excelsior.impl.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import uk.nbforge.excelsior.api.power.PowerApi;

import java.util.function.BiPredicate;

public final class PowerCommands {
    private PowerCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("power")
                .then(sub("grant", PowerApi::grant, "Granted", "Can't grant"))
                .then(sub("revoke", PowerApi::revoke, "Revoked", "Can't revoke"))
                .then(sub("use", PowerApi::activate, "Activated", "Can't use")));

        dispatcher.register(Commands.literal("hero")
                .then(sub("set", PowerApi::setHeroClass, "Class set to", "Unknown class"))
                .then(Commands.literal("clear").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    boolean ok = PowerApi.clearHeroClass(player);
                    ctx.getSource().sendSuccess(
                            () -> Component.literal(ok ? "Class cleared" : "You have no class"), false);
                    return ok ? 1 : 0;
                })));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> sub(
            String name,
            BiPredicate<net.minecraft.server.level.ServerPlayer, Identifier> action,
            String ok, String fail) {
        RequiredArgumentBuilder<CommandSourceStack, Identifier> arg =
                Commands.argument("id", IdentifierArgument.id());

        arg.executes(ctx -> {
            var player = ctx.getSource().getPlayerOrException();
            Identifier id = IdentifierArgument.getId(ctx, "id");
            boolean success = action.test(player, id);
            ctx.getSource().sendSuccess(
                    () -> Component.literal((success ? ok : fail) + " " + id), false);
            return success ? 1 : 0;
        });
        return Commands.literal(name).then(arg);
    }
}
