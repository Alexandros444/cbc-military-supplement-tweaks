package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import com.cainiao1053.cbcmoreshells.munitions.autocannon.bullet.AntiairMachineGunProjectile;
import com.cainiao1053.cbcmoreshells.munitions.big_cannon.AbstractCannonTorpedoProjectile;
import com.cainiao1053.cbcmoreshells.munitions.racked_projectile.AbstractRackedProjectile;

import dev.cbcmstweaks.CbcmsTweaks;
import rbasamoyai.createbigcannons.munitions.autocannon.AbstractAutocannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;

/** Bounces off blocks, for projectiles that use CBC's own physics. */
@Mixin(value = {
    AbstractBigCannonProjectile.class,
    AbstractAutocannonProjectile.class,
    AntiairMachineGunProjectile.class,
    AbstractCannonTorpedoProjectile.class,
    AbstractRackedProjectile.class
}, remap = false)
public abstract class CbcBlockBounceMixin {

    @ModifyExpressionValue(method = "calculateBlockPenetration",
        at = @At(value = "INVOKE", target = "Ljava/lang/Boolean;booleanValue()Z", ordinal = 0),
        slice = @Slice(from = @At(value = "FIELD",
            target = "Lrbasamoyai/createbigcannons/config/CBCCfgMunitions;projectilesCanBounce:Lnet/createmod/catnip/config/ConfigBase$ConfigBool;")))
    private boolean cbcms_tweaks$noBounce(boolean original) {
        return original && CbcmsTweaks.shellsCanBounce();
    }
}
