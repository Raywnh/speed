package com.example.client.gui;

import com.example.ModConfig;
import com.example.network.UpdateConfigPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SpeedConfigScreen extends Screen {
    private final Screen parent;

    private double currentSpeed;
    private int currentTickRate;
    private double currentKnockback;

    private ValueSlider speedSlider;
    private ValueSlider tickSlider;
    private ValueSlider knockbackSlider;

    public SpeedConfigScreen() {
        this(null);
    }

    public SpeedConfigScreen(Screen parent) {
        super(Component.literal("Speed & Ticks Mod Settings"));
        this.parent = parent;
        this.currentSpeed = ModConfig.getSpeedMultiplier();
        this.currentTickRate = ModConfig.getTickRate();
        this.currentKnockback = ModConfig.getKnockbackMultiplier();
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 4;
        int sliderWidth = 260;
        int sliderHeight = 20;

        // 1. Speed Slider (0.1x to 10000x)
        double speedNorm = speedToNormalized(this.currentSpeed);
        this.speedSlider = new ValueSlider(
            centerX - sliderWidth / 2, startY, sliderWidth, sliderHeight,
            speedNorm,
            t -> {
                double speed = normalizedToSpeed(t);
                if (speed >= 10.0) {
                    return Component.literal(String.format("Movement Speed: §e%.0fx§r (Player & Mobs)", speed));
                } else {
                    return Component.literal(String.format("Movement Speed: §e%.1fx§r (Player & Mobs)", speed));
                }
            },
            t -> {
                this.currentSpeed = normalizedToSpeed(t);
                applyChanges();
            }
        );
        this.addRenderableWidget(this.speedSlider);

        // 2. Tick Slider (1 to 20000 TPS flat int)
        double tickNorm = tickRateToNormalized(this.currentTickRate);
        this.tickSlider = new ValueSlider(
            centerX - sliderWidth / 2, startY + 28, sliderWidth, sliderHeight,
            tickNorm,
            t -> {
                int rate = normalizedToTickRate(t);
                return Component.literal(String.format("Tick Rate: §e%d TPS§r", rate));
            },
            t -> {
                this.currentTickRate = normalizedToTickRate(t);
                applyChanges();
            }
        );
        this.addRenderableWidget(this.tickSlider);

        // 3. Knockback Slider (0x to 1000x)
        double knockbackNorm = knockbackToNormalized(this.currentKnockback);
        this.knockbackSlider = new ValueSlider(
            centerX - sliderWidth / 2, startY + 56, sliderWidth, sliderHeight,
            knockbackNorm,
            t -> {
                double kb = normalizedToKnockback(t);
                if (kb == 0.0) {
                    return Component.literal("Knockback: §c0.0x (Disabled)§r");
                } else if (kb >= 10.0) {
                    return Component.literal(String.format("Knockback: §e%.0fx§r (Player & Mobs)", kb));
                } else {
                    return Component.literal(String.format("Knockback: §e%.1fx§r (Player & Mobs)", kb));
                }
            },
            t -> {
                this.currentKnockback = normalizedToKnockback(t);
                applyChanges();
            }
        );
        this.addRenderableWidget(this.knockbackSlider);

        // Reset to Defaults Button
        this.addRenderableWidget(
            Button.builder(Component.literal("Reset to Defaults (1000x / 2000 TPS / 10x)"), btn -> {
                this.currentSpeed = ModConfig.DEFAULT_SPEED;
                this.currentTickRate = ModConfig.DEFAULT_TICK_RATE;
                this.currentKnockback = ModConfig.DEFAULT_KNOCKBACK;

                this.speedSlider.setNormalizedValue(speedToNormalized(this.currentSpeed));
                this.tickSlider.setNormalizedValue(tickRateToNormalized(this.currentTickRate));
                this.knockbackSlider.setNormalizedValue(knockbackToNormalized(this.currentKnockback));

                applyChanges();
            }).bounds(centerX - sliderWidth / 2, startY + 92, sliderWidth, 20).build()
        );

        // Done Button
        this.addRenderableWidget(
            Button.builder(Component.literal("Done"), btn -> this.onClose())
                .bounds(centerX - 100, startY + 120, 200, 20).build()
        );
    }

    private void applyChanges() {
        ModConfig.setSpeedMultiplier(this.currentSpeed);
        ModConfig.setTickRate(this.currentTickRate);
        ModConfig.setKnockbackMultiplier(this.currentKnockback);

        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) {
            ModConfig.applyToServer(mc.getSingleplayerServer(), this.currentSpeed, this.currentTickRate, this.currentKnockback);
        }

        if (ClientPlayNetworking.canSend(UpdateConfigPayload.TYPE)) {
            ClientPlayNetworking.send(new UpdateConfigPayload(this.currentSpeed, this.currentTickRate, this.currentKnockback));
        }
    }

    @Override
    public void onClose() {
        applyChanges();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        super.extractRenderState(extractor, mouseX, mouseY, delta);
        int centerX = this.width / 2;
        int startY = this.height / 4;

        extractor.centeredText(this.font, this.title, centerX, startY - 35, 0xFFFFFF);
        extractor.centeredText(this.font, Component.literal("§7Real-time physics & tickrate controls"), centerX, startY - 20, 0xAAAAAA);
    }

    // Helper conversion methods
    private static double normalizedToSpeed(double t) {
        double raw = Math.pow(10.0, t * 5.0 - 1.0);
        if (raw < 1.0) {
            raw = Math.round(raw * 10.0) / 10.0;
        } else if (raw < 10.0) {
            raw = Math.round(raw * 10.0) / 10.0;
        } else if (raw < 100.0) {
            raw = (double) Math.round(raw);
        } else if (raw < 1000.0) {
            raw = (double) (Math.round(raw / 5.0) * 5);
        } else {
            raw = (double) (Math.round(raw / 50.0) * 50);
        }
        return Math.max(ModConfig.MIN_SPEED, Math.min(ModConfig.MAX_SPEED, raw));
    }

    private static double speedToNormalized(double speed) {
        double clamped = Math.max(0.1, Math.min(ModConfig.MAX_SPEED, speed));
        return (Math.log10(clamped) + 1.0) / 5.0;
    }

    private static int normalizedToTickRate(double t) {
        if (t <= 0.0) return ModConfig.MIN_TICK_RATE;
        if (t >= 1.0) return ModConfig.MAX_TICK_RATE;
        double raw = Math.pow(ModConfig.MAX_TICK_RATE, t);
        int rate;
        if (raw < 20.0) {
            rate = (int) Math.round(raw);
        } else if (raw < 100.0) {
            rate = (int) (Math.round(raw / 5.0) * 5);
        } else if (raw < 1000.0) {
            rate = (int) (Math.round(raw / 25.0) * 25);
        } else {
            rate = (int) (Math.round(raw / 100.0) * 100);
        }
        return Math.max(ModConfig.MIN_TICK_RATE, Math.min(ModConfig.MAX_TICK_RATE, rate));
    }

    private static double tickRateToNormalized(int rate) {
        int clamped = Math.max(ModConfig.MIN_TICK_RATE, Math.min(ModConfig.MAX_TICK_RATE, rate));
        return Math.log(clamped) / Math.log(ModConfig.MAX_TICK_RATE);
    }

    private static double normalizedToKnockback(double t) {
        if (t < 0.005) return 0.0;
        double raw = 1000.0 * t * t * t;
        if (raw < 1.0) {
            raw = Math.round(raw * 10.0) / 10.0;
        } else if (raw < 10.0) {
            raw = Math.round(raw * 10.0) / 10.0;
        } else if (raw < 100.0) {
            raw = (double) Math.round(raw);
        } else {
            raw = (double) (Math.round(raw / 5.0) * 5);
        }
        return Math.max(ModConfig.MIN_KNOCKBACK, Math.min(ModConfig.MAX_KNOCKBACK, raw));
    }

    private static double knockbackToNormalized(double knockback) {
        if (knockback <= 0.0) return 0.0;
        double clamped = Math.min(ModConfig.MAX_KNOCKBACK, knockback);
        return Math.cbrt(clamped / 1000.0);
    }
}
