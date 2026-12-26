package dev.cbcmstweaks;

import com.cainiao1053.cbcmoreshells.munitions.big_cannon.AbstractCannonTorpedoProjectile;
import com.cainiao1053.cbcmoreshells.munitions.racked_projectile.AbstractDepthChargeProjectile;
import com.cainiao1053.cbcmoreshells.munitions.racked_projectile.AbstractRackedTorpedoProjectile;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.remix.CustomExplosion;

public final class UnderwaterExplosions {

    private UnderwaterExplosions() {}

    /** Torpedoes and depth charges are left alone: their explosions are already balanced for water. */
    public static boolean ignoresWater(Explosion explosion) {
        if (!(explosion instanceof CustomExplosion) || CbcmsTweaks.CONFIG.underwaterExplosionDamage.getF() <= 0)
            return false;
        Entity source = explosion.getDirectSourceEntity();
        return !(source instanceof AbstractCannonTorpedoProjectile || source instanceof AbstractRackedTorpedoProjectile
            || source instanceof AbstractDepthChargeProjectile);
    }

    /** Water, or a plant in it. Waterlogged blocks with a hull, such as slabs, do not count. */
    @SuppressWarnings("deprecation")
    public static boolean isOpenWater(BlockState state) {
        return state.getFluidState().is(FluidTags.WATER) && (state.getBlock() instanceof LiquidBlock || !state.blocksMotion());
    }
}
