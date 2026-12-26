package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.cbcmstweaks.FluidDrag;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;

/** Create Big Cannons' own shells already have fluid drag; this makes the config value apply to them. */
@Mixin(AbstractCannonProjectile.class)
public abstract class CbcFluidDragMixin {

    @ModifyExpressionValue(method = "getDragForce", at = @At(value = "INVOKE", remap = false,
        target = "Lrbasamoyai/createbigcannons/munitions/config/FluidDragHandler;getFluidDrag(Lnet/minecraft/world/level/material/FluidState;)D"))
    private double cbcms_tweaks$scaleFluidDrag(double fluidDrag) {
        return FluidDrag.scaleCbcDrag(fluidDrag);
    }
}
