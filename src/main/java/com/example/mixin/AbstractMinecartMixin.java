package com.example.mixin;

import com.example.ModConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractMinecart.class)
public abstract class AbstractMinecartMixin {

    @Inject(method = "getMaxSpeed", at = @At("RETURN"), cancellable = true)
    private void modifyMaxSpeed(ServerLevel level, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(cir.getReturnValue() * ModConfig.getSpeedMultiplier());
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void accelerateWhenRidden(CallbackInfo ci) {
        AbstractMinecart cart = (AbstractMinecart) (Object) this;
        double speedMult = ModConfig.getSpeedMultiplier();
        if (speedMult > 1.0 && cart.isVehicle()) {
            Vec3 delta = cart.getDeltaMovement();
            double hDist = delta.horizontalDistance();
            if (hDist > 0.001) {
                double targetMax = Math.min(0.4 * speedMult, 1000.0);
                if (hDist < targetMax) {
                    double boost = Math.min(targetMax, hDist * (1.0 + Math.min(speedMult - 1.0, 10.0) * 0.1));
                    cart.setDeltaMovement(delta.x * (boost / hDist), delta.y, delta.z * (boost / hDist));
                }
            }
        }
    }
}

