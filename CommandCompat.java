package dev.zeyn.souls.compat;

import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;

public final class CommandCompat {
    public static RequiredArgumentBuilder<CommandSourceStack, Integer> amount(String name) {
        return Commands.argument(name, IntegerArgument.integer(0, 1_000_000_000));
    }

    public static int getAmount(CommandContext<CommandSourceStack> context, String name) {
        return IntegerArgument.getInteger(context, name);
    }
}
