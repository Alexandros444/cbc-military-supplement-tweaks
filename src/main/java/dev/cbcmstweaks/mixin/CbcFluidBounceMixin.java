package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.cbcmstweaks.CbcmsTweaks;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;

/** Bounces off water, for projectiles that use CBC's own physics. */
@Mixin(value = {
    AbstractCannonProjectile.class
}, remap = false)
public abstract class CbcFluidBounceMixin {

    @ModifyExpressionValue(method = "onImpactFluid",
        at = @At(value = "INVOKE", target = "Ljava/lang/Boolean;booleanValue()Z", ordinal = 0),
        slice = @Slice(from = @At(value = "FIELD",
            target = "Lrbasamoyai/createbigcannons/config/CBCCfgMunitions;projectilesCanBounce:Lnet/createmod/catnip/config/ConfigBase$ConfigBool;")))
    private boolean cbcms_tweaks$noBounce(boolean original) {
        return original && CbcmsTweaks.shellsCanBounce();
    }
}
