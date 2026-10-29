package com.example.mixin;

import com.example.ModConfig;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AttributeInstance.class)
public abstract class AttributeInstanceMixin {

    @Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
    private void modifyAttributeValue(CallbackInfoReturnable<Double> cir) {
        AttributeInstance instance = (AttributeInstance) (Object) this;
        if (instance.getAttribute().is(Attributes.MOVEMENT_SPEED) || instance.getAttribute().is(Attributes.FLYING_SPEED)) {
            cir.setReturnValue(cir.getReturnValue() * ModConfig.getSpeedMultiplier());
        }
    }
}
