package com.example.mixin;

import com.example.ModConfig;
import net.minecraft.server.ServerTickRateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerTickRateManager.class)
public class ServerTickRateManagerMixin {
    @Inject(method = "setTickRate", at = @At("HEAD"))
    private void onSetTickRate(float rate, CallbackInfo ci) {
        ModConfig.setTickRate(Math.round(rate));
    }
}
