package com.example.mixin;

import com.example.ModConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /**
     * For Player: modify MOVEMENT_SPEED and FLYING_SPEED attributes directly.
     * For Mobs: DO NOT modify MOVEMENT_SPEED attribute here because mob PathNavigation
     * computes path timeout as: (dist / speed) * 20. If attribute is multiplied by 500x,
     * every mob's path navigation times out every tick, triggering 100,000+ A* pathfinding
     * recalculations per second across mobs and crashing the server tick rate to 20 or lower.
     * Mob speed is safely scaled during movement execution (getFrictionInfluencedSpeed, etc.).
     */
    @Inject(
        method = "getAttributeValue(Lnet/minecraft/core/Holder;)D",
        at = @At("RETURN"),
        cancellable = true
    )
    private void modifyAttributeValue(Holder<Attribute> attribute, CallbackInfoReturnable<Double> cir) {
        if ((Object) this instanceof Player) {
            if (attribute.is(Attributes.MOVEMENT_SPEED) || attribute.is(Attributes.FLYING_SPEED)) {
                cir.setReturnValue(cir.getReturnValue() * ModConfig.getSpeedMultiplier());
            }
        }
    }

    /**
     * Scales mob ground and air speed during travel physics execution.
     */
    @Inject(
        method = "getFrictionInfluencedSpeed",
        at = @At("RETURN"),
        cancellable = true
    )
    private void modifyMobFrictionInfluencedSpeed(float friction, CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof Player)) {
            double mult = ModConfig.getSpeedMultiplier();
            if (mult != 1.0) {
                cir.setReturnValue((float) (cir.getReturnValue() * getSafeMobSpeedMultiplier(mult)));
            }
        }
    }

    /**
     * Scales mob flying speed during movement.
     */
    @Inject(
        method = "getFlyingSpeed",
        at = @At("RETURN"),
        cancellable = true
    )
    private void modifyMobFlyingSpeed(CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof Player)) {
            double mult = ModConfig.getSpeedMultiplier();
            if (mult != 1.0) {
                cir.setReturnValue((float) (cir.getReturnValue() * getSafeMobSpeedMultiplier(mult)));
            }
        }
    }

    @Unique
    private double getSafeMobSpeedMultiplier(double mult) {
        if (mult <= 1.0) {
            return mult;
        }
        LivingEntity entity = (LivingEntity) (Object) this;
        // If ridden by a player, allow full player-level speed
        if (entity.isVehicle() && entity.hasControllingPassenger() && entity.getControllingPassenger() instanceof Player) {
            return mult;
        }
        // For autonomous mobs: cap per-tick displacement so voxel collision checks and chunk borders
        // don't freeze the server thread when tick rate is high (e.g. 2000 TPS).
        // At 2000 TPS, entities already tick 100x faster, so a 2.0x displacement gives 200x real-time speed.
        int tps = ModConfig.getTickRate();
        if (tps <= 20) {
            return Math.min(mult, 8.0);
        } else if (tps <= 100) {
            return Math.min(mult, 4.0);
        } else {
            return Math.min(mult, 2.0);
        }
    }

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
        double mult = ModConfig.getSpeedMultiplier();
        if ((Object) this instanceof Player) {
            return (float) (speed * mult);
        }
        return (float) (speed * getSafeMobSpeedMultiplier(mult));
    }

    @ModifyArg(
        method = "travelInLava",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V"),
        index = 0
    )
    private float modifyLavaMoveRelative(float speed) {
        double mult = ModConfig.getSpeedMultiplier();
        if ((Object) this instanceof Player) {
            return (float) (speed * mult);
        }
        return (float) (speed * getSafeMobSpeedMultiplier(mult));
    }

    @ModifyConstant(
        method = "jumpInLiquid",
        constant = @Constant(doubleValue = 0.03999999910593033D)
    )
    private double modifyWaterJumpPower(double original) {
        double mult = ModConfig.getSpeedMultiplier();
        if ((Object) this instanceof Player) {
            return original * mult;
        }
        return original * Math.min(mult, 2.0);
    }

    @ModifyConstant(
        method = "goDownInWater",
        constant = @Constant(doubleValue = -0.03999999910593033D)
    )
    private double modifyWaterSinkPower(double original) {
        double mult = ModConfig.getSpeedMultiplier();
        if ((Object) this instanceof Player) {
            return original * mult;
        }
        return original * Math.min(mult, 2.0);
    }
}
