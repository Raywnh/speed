package com.example.client;

import com.example.ModConfig;
import com.example.client.gui.SpeedConfigScreen;
import com.example.network.SyncConfigPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

public class TemplateModClient implements ClientModInitializer {
    public static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        // Register client receiver for config sync from server
        ClientPlayNetworking.registerGlobalReceiver(SyncConfigPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                ModConfig.setSpeedMultiplier(payload.speed());
                ModConfig.setTickRate(payload.tickRate());
                ModConfig.setKnockbackMultiplier(payload.knockback());
            });
        });

        // Register Keybinding (Default 'K')
        openGuiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.template-mod.open_gui",
            InputConstants.KEY_K,
            KeyMapping.Category.MISC
        ));

        // Listen for key presses during client tick
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.gui != null) {
                    client.gui.setScreen(new SpeedConfigScreen(client.gui.screen()));
                }
            }
        });

        // Client command /speedgui to open the screen
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                ClientCommands.literal("speedgui")
                    .executes(context -> {
                        Minecraft mc = Minecraft.getInstance();
                        mc.schedule(() -> {
                            if (mc.gui != null) {
                                mc.gui.setScreen(new SpeedConfigScreen(mc.gui.screen()));
                            }
                        });
                        return 1;
                    })
            );
        });

        // Add "Speed Mod" button to the Pause Menu (top-right corner)
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof PauseScreen) {
                Screens.getWidgets(screen).add(
                    Button.builder(Component.literal("⚡ Speed Mod"), btn -> {
                        if (client.gui != null) {
                            client.gui.setScreen(new SpeedConfigScreen(screen));
                        }
                    }).bounds(screen.width - 110, 10, 100, 20).build()
                );
            }
        });
    }
}
