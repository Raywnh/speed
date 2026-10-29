package com.example.mixin;

import com.example.ModConfig;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @ModifyConstant(
        method = "handleMoveVehicle",
        constant = @Constant(doubleValue = 100.0)
    )
    private double modifyMaxVehicleSpeedCheck(double original) {
        double mult = ModConfig.getSpeedMultiplier();
        return original * Math.max(1.0, mult * mult);
    }

    @ModifyConstant(
        method = "handleMovePlayer",
        constant = @Constant(floatValue = 100.0f)
    )
    private float modifyMaxPlayerMovementSpeed(float original) {
        double mult = ModConfig.getSpeedMultiplier();
        return (float) (original * Math.max(1.0, mult * mult));
    }

    @ModifyConstant(
        method = "handleMovePlayer",
        constant = @Constant(floatValue = 300.0f)
    )
    private float modifyMaxPlayerFallMovementSpeed(float original) {
        double mult = ModConfig.getSpeedMultiplier();
        return (float) (original * Math.max(1.0, mult * mult));
    }
}
