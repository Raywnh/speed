package com.example.mixin;

import com.example.ModConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @ModifyVariable(
        method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private double modifyKnockbackStrength(double power) {
        return power * ModConfig.getKnockbackMultiplier();
    }

    @ModifyConstant(
        method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V",
        constant = @Constant(doubleValue = 0.4)
    )
    private double modifyMaxVerticalKnockback(double original) {
        return original * ModConfig.getKnockbackMultiplier();
    }

    @Inject(
        method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V",
        at = @At("TAIL")
    )
    private void applyMountedAndWaterKnockback(double power, double xd, double zd, DamageSource damageSource, float f, boolean bl, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        double kbMult = ModConfig.getKnockbackMultiplier();
        if (kbMult == 0.0) {
            entity.setDeltaMovement(Vec3.ZERO);
            if (entity.isPassenger() && entity.getVehicle() != null) {
                entity.getVehicle().setDeltaMovement(Vec3.ZERO);
            }
            return;
        }

        // 1. Mounted knockback: transfer knockback to vehicle so boat/cart/mount gets propelled
        if (entity.isPassenger() && entity.getVehicle() != null) {
            Entity vehicle = entity.getVehicle();
            while (xd * xd + zd * zd < 1.0E-5D) {
                xd = (entity.getRandom().nextDouble() - entity.getRandom().nextDouble()) * 0.01D;
                zd = (entity.getRandom().nextDouble() - entity.getRandom().nextDouble()) * 0.01D;
            }
            Vec3 dir = (new Vec3(xd, 0.0D, zd)).normalize().scale(power);
            Vec3 vDelta = vehicle.getDeltaMovement();
            double vert = (vehicle.onGround() || vehicle.isInWater()) ? Math.min(0.4D * kbMult, vDelta.y / 2.0D + power) : vDelta.y;
            vehicle.setDeltaMovement(
                vDelta.x / 2.0D - dir.x,
                vert,
                vDelta.z / 2.0D - dir.z
            );
        }

        // 2. Swimming knockback: vanilla skips vertical knockback when !onGround. In water, apply vertical knockback!
        if (entity.isInWater() && !entity.onGround()) {
            Vec3 currentDelta = entity.getDeltaMovement();
            double vert = Math.min(0.4D * kbMult, currentDelta.y / 2.0D + power);
            entity.setDeltaMovement(currentDelta.x, vert, currentDelta.z);
        }
    }

    @ModifyArg(
        method = "travelInWater",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V"),
        index = 0
    )
    private float modifyWaterMoveRelative(float speed) {
        return (float) (speed * ModConfig.getSpeedMultiplier());
    }

    @ModifyArg(
        method = "travelInLava",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V"),
        index = 0
    )
    private float modifyLavaMoveRelative(float speed) {
        return (float) (speed * ModConfig.getSpeedMultiplier());
    }

    @ModifyConstant(
        method = "jumpInLiquid",
        constant = @Constant(doubleValue = 0.03999999910593033D)
    )
    private double modifyWaterJumpPower(double original) {
        return original * ModConfig.getSpeedMultiplier();
    }

    @ModifyConstant(
        method = "goDownInWater",
        constant = @Constant(doubleValue = -0.03999999910593033D)
    )
    private double modifyWaterSinkPower(double original) {
        return original * ModConfig.getSpeedMultiplier();
    }
}
