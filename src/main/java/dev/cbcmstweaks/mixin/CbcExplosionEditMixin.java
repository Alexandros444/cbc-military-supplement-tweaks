package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import rbasamoyai.createbigcannons.munitions.ImpactExplosion;
import rbasamoyai.createbigcannons.munitions.ShellExplosion;
import rbasamoyai.createbigcannons.munitions.big_cannon.mortar_stone.MortarStoneExplosion;

/**
 * These explosions write the block they pass through back to the world, slightly damaged. For air that
 * does nothing, except where ExplosionMixin shows water as air: there it would delete the water.
 */
@Mixin({ ShellExplosion.class, ImpactExplosion.class, MortarStoneExplosion.class })
public abstract class CbcExplosionEditMixin {

    @Inject(method = "editBlock", at = @At("HEAD"), cancellable = true)
    private void cbcms_tweaks$keepWater(Level level, BlockPos pos, BlockState state, FluidState fluid, float power, CallbackInfo ci) {
        if (state.isAir())
            ci.cancel();
    }
}
