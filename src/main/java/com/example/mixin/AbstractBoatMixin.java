package com.example.mixin;

import com.example.ModConfig;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoat.class)
public abstract class AbstractBoatMixin {
    @Unique
    private Vec3 preControlDelta;

    @Inject(method = "controlBoat", at = @At("HEAD"))
    private void capturePreControlDelta(CallbackInfo ci) {
        AbstractBoat boat = (AbstractBoat) (Object) this;
        this.preControlDelta = boat.getDeltaMovement();
    }

    @Inject(method = "controlBoat", at = @At("TAIL"))
    private void applySpeedMultiplierToBoat(CallbackInfo ci) {
        AbstractBoat boat = (AbstractBoat) (Object) this;
        double speedMult = ModConfig.getSpeedMultiplier();
        if (speedMult != 1.0 && this.preControlDelta != null) {
            Vec3 currentDelta = boat.getDeltaMovement();
            Vec3 diff = currentDelta.subtract(this.preControlDelta);
            if (diff.lengthSqr() > 1.0E-6D) {
                boat.setDeltaMovement(this.preControlDelta.add(diff.scale(speedMult)));
            }
        }
    }
}

