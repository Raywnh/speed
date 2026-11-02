package com.example;

import com.example.command.ModCommands;
import com.example.network.SyncConfigPayload;
import com.example.network.UpdateConfigPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TemplateMod implements ModInitializer {
    public static final String MOD_ID = "template-mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Speed, Tick, and Knockback Mod...");

        // Register custom payload types for networking
        PayloadTypeRegistry.clientboundPlay().register(SyncConfigPayload.TYPE, SyncConfigPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(UpdateConfigPayload.TYPE, UpdateConfigPayload.STREAM_CODEC);

        // Server receiver for config updates from client sliders
        ServerPlayNetworking.registerGlobalReceiver(UpdateConfigPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer server = context.server();

            // Check permissions: allow in singleplayer or if player has gamemaster/operator permission
            if (server.isSingleplayer() || player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
                server.execute(() -> {
                    int mask = payload.mask();
                    if ((mask & UpdateConfigPayload.MASK_ALL) == UpdateConfigPayload.MASK_ALL) {
                        ModConfig.applyToServer(server, payload.speed(), payload.tickRate(), payload.knockback());
                    } else {
                        if ((mask & UpdateConfigPayload.MASK_SPEED) != 0) {
                            ModConfig.setSpeedOnServer(server, payload.speed());
                        }
                        if ((mask & UpdateConfigPayload.MASK_TICK) != 0) {
                            ModConfig.setTickRateOnServer(server, payload.tickRate());
                        }
                        if ((mask & UpdateConfigPayload.MASK_KNOCKBACK) != 0) {
                            ModConfig.setKnockbackOnServer(server, payload.knockback());
                        }
                    }
                });
            }
        });

        // Set default tickrate on server start
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            if (server.tickRateManager() != null) {
                server.tickRateManager().setTickRate((float) ModConfig.getTickRate());
            }
        });

        // Sync config to joining players
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ModConfig.syncToPlayer(handler.getPlayer());
        });

        // Register commands: /speed, /tick, /knockback
        CommandRegistrationCallback.EVENT.register(ModCommands::register);

        LOGGER.info("Speed Mod initialized successfully.");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
