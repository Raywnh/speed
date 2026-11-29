package com.example;

import com.example.network.SyncConfigPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class ModConfig {
    public static final double DEFAULT_SPEED = 1.0;
    public static final double MIN_SPEED = 0.1;
    public static final double MAX_SPEED = 1000.0;

    public static final int DEFAULT_TICK_RATE = 20;
    public static final int MIN_TICK_RATE = 1;
    public static final int MAX_TICK_RATE = 2000;

    public static final double DEFAULT_KNOCKBACK = 1.0;
    public static final double MIN_KNOCKBACK = 0.0;
    public static final double MAX_KNOCKBACK = 10.0;

    private static double speedMultiplier = DEFAULT_SPEED;
    private static int tickRate = DEFAULT_TICK_RATE;
    private static double knockbackMultiplier = DEFAULT_KNOCKBACK;

    public static double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public static void setSpeedMultiplier(double speed) {
        speedMultiplier = Math.max(MIN_SPEED, Math.min(MAX_SPEED, speed));
    }

    public static int getTickRate() {
        return tickRate;
    }

    public static void setTickRate(int rate) {
        tickRate = Math.max(MIN_TICK_RATE, Math.min(MAX_TICK_RATE, rate));
    }

    public static double getKnockbackMultiplier() {
        return knockbackMultiplier;
    }

    public static void setKnockbackMultiplier(double knockback) {
        knockbackMultiplier = Math.max(MIN_KNOCKBACK, Math.min(MAX_KNOCKBACK, knockback));
    }

    public static void resetToDefaults(MinecraftServer server) {
        applyToServer(server, DEFAULT_SPEED, DEFAULT_TICK_RATE, DEFAULT_KNOCKBACK);
    }

    public static void applyToServer(MinecraftServer server, double speed, int newTickRate, double knockback) {
        setSpeedMultiplier(speed);
        setTickRate(newTickRate);
        setKnockbackMultiplier(knockback);

        if (server != null) {
            if (server.tickRateManager() != null) {
                server.tickRateManager().setTickRate((float) tickRate);
            }
            syncToAll(server);
        }
    }

    public static void setSpeedOnServer(MinecraftServer server, double speed) {
        setSpeedMultiplier(speed);
        if (server != null) {
            syncToAll(server);
        }
    }

    public static void setTickRateOnServer(MinecraftServer server, int rate) {
        setTickRate(rate);
        if (server != null) {
            if (server.tickRateManager() != null) {
                server.tickRateManager().setTickRate((float) tickRate);
            }
            syncToAll(server);
        }
    }

    public static void setKnockbackOnServer(MinecraftServer server, double knockback) {
        setKnockbackMultiplier(knockback);
        if (server != null) {
            syncToAll(server);
        }
    }

    public static void syncToAll(MinecraftServer server) {
        if (server == null) return;
        int effectiveTps = (server.tickRateManager() != null)
                ? Math.round(server.tickRateManager().tickrate())
                : tickRate;
        SyncConfigPayload payload = new SyncConfigPayload(speedMultiplier, effectiveTps, knockbackMultiplier);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void syncToPlayer(ServerPlayer player) {
        if (player == null) return;
        MinecraftServer server = player.level().getServer();
        int effectiveTps = (server != null && server.tickRateManager() != null)
                ? Math.round(server.tickRateManager().tickrate())
                : tickRate;
        SyncConfigPayload payload = new SyncConfigPayload(speedMultiplier, effectiveTps, knockbackMultiplier);
        ServerPlayNetworking.send(player, payload);
    }
}
