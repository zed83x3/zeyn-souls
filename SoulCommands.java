package dev.zeyn.souls;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.zeyn.souls.compat.CommandCompat;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

import java.util.function.LongBinaryOperator;

public final class SoulCommands {
    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var root = Commands.literal("souls").executes(SoulCommands::own);

        root.then(Commands.literal("shop").executes(c -> {
            if (ShopService.open(c.getSource().getPlayerOrException())) return 1;
            c.getSource().sendFailure(Component.literal("The shop needs Zeyn Souls on your client."));
            return 0;
        }));

        root.then(Commands.literal("balance").executes(SoulCommands::own)
                .then(Commands.argument("player", EntityArgument.player())
                        .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
                        .executes(c -> {
                            ServerPlayer target = EntityArgument.getPlayer(c, "player");
                            report(c, target);
                            return 1;
                        })));

        root.then(admin("add", Long::sum));
        root.then(admin("remove", (old, amount) -> old - amount));
        root.then(admin("set", (old, amount) -> amount));
        dispatcher.register(root);
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> admin(
            String name, LongBinaryOperator operation) {
        return Commands.literal(name)
                .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
                .then(Commands.argument("player", EntityArgument.player())
                        .then(CommandCompat.amount("amount").executes(c -> {
                            ServerPlayer target = EntityArgument.getPlayer(c, "player");
                            int amount = CommandCompat.getAmount(c, "amount");
                            SoulBank.set(target, operation.applyAsLong(SoulBank.get(target), amount));
                            report(c, target);
                            return 1;
                        })));
    }

    private static int own(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        int balance = SoulBank.get(player);
        c.getSource().sendSuccess(() -> Component.literal("Soul: " + balance), false);
        return balance;
    }

    private static void report(CommandContext<CommandSourceStack> c, ServerPlayer target) {
        String line = target.getName().getString() + " - Soul: " + SoulBank.get(target);
        c.getSource().sendSuccess(() -> Component.literal(line), false);
    }
}
