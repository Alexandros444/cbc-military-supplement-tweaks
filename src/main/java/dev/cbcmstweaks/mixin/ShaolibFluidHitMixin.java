package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.verr1.shaolib.munitions.projectile.impact.MunitionImpactPipeline;

/** shaolib ray traces shells against fluids too, so the water surface stopped them like a solid block. */
@Mixin(value = MunitionImpactPipeline.class, remap = false)
public abstract class ShaolibFluidHitMixin {

    @ModifyArg(method = "<clinit>", require = 2, at = @At(value = "INVOKE",
        target = "Lcom/verr1/shaolib/api/raycast/RaycastOptions$Builder;includeFluids(Z)Lcom/verr1/shaolib/api/raycast/RaycastOptions$Builder;"))
    private static boolean cbcms_tweaks$passThroughFluid(boolean includeFluids) {
        return false;
    }
}
