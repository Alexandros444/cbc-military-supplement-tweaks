package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.cainiao1053.cbcmoreshells.munitions.dual_cannon.shaolib.DualCannonBehavior;
import com.cainiao1053.cbcmoreshells.munitions.dual_cannon.shaolib.DualCannonState;
import com.verr1.shaolib.api.projectile.ProjectileInstance;
import com.verr1.shaolib.api.projectile.ProjectileServerContext;

import dev.cbcmstweaks.CbcmsTweaks;
import dev.cbcmstweaks.FluidDrag;
import dev.cbcmstweaks.UnderwaterTime;

/**
 * Dual cannon shells vanish after a few seconds (their range limit), which can be right after
 * entering water. This gives them a little more time there, but not enough for many to pile up.
 */
@Mixin(value = DualCannonBehavior.class, remap = false)
public abstract class DualCannonLifetimeMixin {

    @Inject(method = "expireOnLifetime", at = @At("HEAD"))
    private void cbcms_tweaks$pauseInFluid(ProjectileServerContext<DualCannonState> context, CallbackInfoReturnable<Boolean> cir) {
        ProjectileInstance projectile = context.projectile();
        DualCannonState state = context.state();
        UnderwaterTime time = (UnderwaterTime) (Object) state;
        int extra = time.cbcms_tweaks$getExtraTicks();
        if (state.lifetimeTicks() > 0 && !projectile.isEmbedded() && extra < CbcmsTweaks.CONFIG.underwaterLifetimeBonus.get()
            && FluidDrag.isInFluid(context.level(), projectile.position())) {
            state.setLifetimeTicks(state.lifetimeTicks() + 1);
            time.cbcms_tweaks$setExtraTicks(extra + 1);
        }
    }
}
