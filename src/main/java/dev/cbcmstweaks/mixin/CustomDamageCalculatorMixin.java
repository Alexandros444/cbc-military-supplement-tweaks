package dev.cbcmstweaks.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;

import dev.cbcmstweaks.UnderwaterExplosions;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/** Used by all explosions of Create Big Cannons, and by Sable for the blocks of ships hit by them. */
@Mixin(targets = "rbasamoyai.createbigcannons.remix.CustomExplosion$CustomDamageCalculator")
public abstract class CustomDamageCalculatorMixin extends ExplosionDamageCalculator {

    @Override
    public Optional<Float> getBlockExplosionResistance(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, FluidState fluid) {
        // Waterlogged ship blocks: count the block itself, not the water in it.
        if (fluid.is(FluidTags.WATER) && UnderwaterExplosions.ignoresWater(explosion)) {
            if (UnderwaterExplosions.isOpenWater(state))
                return Optional.empty();
            fluid = Fluids.EMPTY.defaultFluidState();
        }
        return super.getBlockExplosionResistance(explosion, level, pos, state, fluid);
    }

    @Override
    public boolean shouldBlockExplode(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, float power) {
        // Without water's resistance the explosion would otherwise replace the water with air.
        if (UnderwaterExplosions.isOpenWater(state.isAir() ? level.getBlockState(pos) : state)
            && UnderwaterExplosions.ignoresWater(explosion))
            return false;
        return super.shouldBlockExplode(explosion, level, pos, state, power);
    }
}
