package com.example.command;

import com.example.ModConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public class ModCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection environment) {
        registerSpeedCommand(dispatcher);
        registerTickCommand(dispatcher);
        registerKnockbackCommand(dispatcher);
    }

    private static void registerSpeedCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("speed")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(ModCommands::showSpeedInfo)
                .then(
                    Commands.argument("value", DoubleArgumentType.doubleArg(ModConfig.MIN_SPEED, ModConfig.MAX_SPEED))
                        .executes(ModCommands::setSpeed)
                )
        );
    }

    private static int showSpeedInfo(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        double current = ModConfig.getSpeedMultiplier();
        source.sendSuccess(() -> Component.literal(
            String.format("§b[Speed Mod] Current Movement Speed: §e%.1fx§b. Usage: §f/speed <value>§b (up to 1000x) or press §6'K'§b for sliders GUI.", current)
        ), false);
        return 1;
    }

    private static int setSpeed(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        double speed = DoubleArgumentType.getDouble(context, "value");
        MinecraftServer server = source.getServer();

        ModConfig.setSpeedOnServer(server, speed);
        source.sendSuccess(() -> Component.literal(
            String.format("§b[Speed Mod] Movement speed set to §e%.1fx§b.", speed)
        ), true);
        return 1;
    }

    private static void registerTickCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("tick")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(ModCommands::showTickInfo)
                .then(
                    Commands.argument("tps", IntegerArgumentType.integer(ModConfig.MIN_TICK_RATE, ModConfig.MAX_TICK_RATE))
                        .executes(ModCommands::setTick)
                )
        );
    }

    private static int showTickInfo(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        int currentRate = ModConfig.getTickRate();
        source.sendSuccess(() -> Component.literal(
            String.format("§b[Speed Mod] Current Tick Rate: §e%d TPS§b. Usage: §f/tick <tps>§b (1 to 2000) or press §6'K'§b for sliders GUI.", currentRate)
        ), false);
        return 1;
    }

    private static int setTick(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        int tps = IntegerArgumentType.getInteger(context, "tps");
        MinecraftServer server = source.getServer();

        ModConfig.setTickRateOnServer(server, tps);
        source.sendSuccess(() -> Component.literal(
            String.format("§b[Speed Mod] Tick rate set to §e%d TPS§b.", tps)
        ), true);
        return 1;
    }

    private static void registerKnockbackCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("knockback")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(ModCommands::showKnockbackInfo)
                .then(
                    Commands.argument("value", DoubleArgumentType.doubleArg(ModConfig.MIN_KNOCKBACK, ModConfig.MAX_KNOCKBACK))
                        .executes(ModCommands::setKnockback)
                )
        );
    }

    private static int showKnockbackInfo(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        double current = ModConfig.getKnockbackMultiplier();
        source.sendSuccess(() -> Component.literal(
            String.format("§b[Speed Mod] Current Knockback: §e%.1fx§b. Usage: §f/knockback <value>§b (0x to 10x) or press §6'K'§b for sliders GUI.", current)
        ), false);
        return 1;
    }

    private static int setKnockback(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        double knockback = DoubleArgumentType.getDouble(context, "value");
        MinecraftServer server = source.getServer();

        ModConfig.setKnockbackOnServer(server, knockback);
        source.sendSuccess(() -> Component.literal(
            String.format("§b[Speed Mod] Knockback set to §e%.1fx§b.", knockback)
        ), true);
        return 1;
    }
}
