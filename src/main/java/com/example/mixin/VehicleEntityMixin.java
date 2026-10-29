package com.example.mixin;

import com.example.ModConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VehicleEntity.class)
public abstract class VehicleEntityMixin {

    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void applyVehicleKnockbackOnHurt(ServerLevel level, DamageSource damageSource, float amount, CallbackInfoReturnable<Boolean> cir) {
        double kbMult = ModConfig.getKnockbackMultiplier();
        if (kbMult > 0.0 && damageSource != null && damageSource.getEntity() != null) {
            VehicleEntity vehicle = (VehicleEntity) (Object) this;
            Entity attacker = damageSource.getEntity();
            double xd = vehicle.getX() - attacker.getX();
            double zd = vehicle.getZ() - attacker.getZ();
            if (xd * xd + zd * zd < 1.0E-5D) {
                xd = (level.getRandom().nextDouble() - 0.5) * 0.1;
                zd = (level.getRandom().nextDouble() - 0.5) * 0.1;
            }
            Vec3 dir = (new Vec3(xd, 0.0D, zd)).normalize().scale(0.4D * kbMult);
            Vec3 delta = vehicle.getDeltaMovement();
            double vert = (vehicle.onGround() || vehicle.isInWater()) ? 0.3D * Math.min(kbMult, 10.0) : delta.y;
            vehicle.setDeltaMovement(delta.x / 2.0D + dir.x, vert, delta.z / 2.0D + dir.z);
        }
    }
}
