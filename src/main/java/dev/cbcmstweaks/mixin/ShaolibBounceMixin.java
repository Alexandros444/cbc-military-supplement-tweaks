package dev.cbcmstweaks.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.verr1.shaolib.munitions.projectile.impact.CbcLikePenetrationModel;

import dev.cbcmstweaks.CbcmsTweaks;

/**
 * Shells built on shaolib never look at CBC's projectilesCanBounce. An empty result is what these
 * methods already return when a bounce roll fails, so the shell stops or detonates as usual.
 */
@Mixin(value = {
    CbcLikePenetrationModel.class,
    com.verr1.shaolib.munitions.projectile.dual_cannon.DualCannonPenetrationModel.class,
    com.cainiao1053.cbcmoreshells.munitions.dual_cannon.shaolib.DualCannonPenetrationModel.class
}, remap = false)
public abstract class ShaolibBounceMixin {

    @Inject(method = "tryBounce", at = @At("HEAD"), cancellable = true)
    private static void cbcms_tweaks$noBounce(CallbackInfoReturnable<Optional<?>> cir) {
        if (!CbcmsTweaks.shellsCanBounce())
            cir.setReturnValue(Optional.empty());
    }
}
