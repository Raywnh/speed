package com.example.mixin;

import com.example.ModConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerTickRateManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerTickRateManager.class)
public class ServerTickRateManagerMixin {
    @Shadow @Final private MinecraftServer server;

    @Inject(method = "setTickRate", at = @At("TAIL"))
    private void onSetTickRate(float rate, CallbackInfo ci) {
        int r = Math.round(rate);
        ModConfig.setTickRate(r);
        if (this.server != null) {
            ModConfig.syncToAll(this.server);
        }
    }
}
