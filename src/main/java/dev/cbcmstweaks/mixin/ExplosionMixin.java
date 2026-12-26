package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.cbcmstweaks.CbcmsTweaks;
import dev.cbcmstweaks.UnderwaterExplosions;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * Lets shell explosions pass through water. Showing water as air also matters for Sable, which only
 * looks for ships where the world itself has air, so ships in water took no explosion damage at all.
 */
@Mixin(Explosion.class)
public abstract class ExplosionMixin {

    @Shadow @Final private Level level;

    @Unique private boolean cbcms_tweaks$ignoresWater;
    @Unique private float cbcms_tweaks$powerScale = 1;

    @Inject(method = "explode", at = @At("HEAD"))
    private void cbcms_tweaks$prepare(CallbackInfo ci) {
        Explosion self = (Explosion) (Object) this;
        this.cbcms_tweaks$ignoresWater = UnderwaterExplosions.ignoresWater(self);
        this.cbcms_tweaks$powerScale = this.cbcms_tweaks$ignoresWater
            && this.level.getFluidState(BlockPos.containing(self.center())).is(FluidTags.WATER)
            ? CbcmsTweaks.CONFIG.underwaterExplosionDamage.getF() : 1;
    }

    /** The first read is the strength of the rays that break blocks. The second is the reach for entities. */
    @ModifyExpressionValue(method = "explode", at = @At(value = "FIELD", ordinal = 0,
        target = "Lnet/minecraft/world/level/Explosion;radius:F"))
    private float cbcms_tweaks$scalePower(float radius) {
        return radius * this.cbcms_tweaks$powerScale;
    }

    @ModifyExpressionValue(method = "explode", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState cbcms_tweaks$waterAsAir(BlockState state) {
        return this.cbcms_tweaks$ignoresWater && UnderwaterExplosions.isOpenWater(state) ? Blocks.AIR.defaultBlockState() : state;
    }

    @ModifyExpressionValue(method = "explode", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"))
    private FluidState cbcms_tweaks$noWaterResistance(FluidState fluid) {
        return this.cbcms_tweaks$ignoresWater && fluid.is(FluidTags.WATER) ? Fluids.EMPTY.defaultFluidState() : fluid;
    }
}
