package dev.cbcmstweaks;

import com.verr1.shaolib.api.cache.CacheBlockSample;
import com.verr1.shaolib.api.cache.CacheQueryOptions;
import com.verr1.shaolib.api.cache.QuerySourcePolicy;
import com.verr1.shaolib.api.cache.ShaolibCache;
import com.verr1.shaolib.api.cache.StaleCachePolicy;
import com.verr1.shaolib.api.projectile.ProjectileInstance;
import com.verr1.shaolib.cache.core.BlockSummary;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.munitions.config.FluidDragHandler;

/** Create Big Cannons' fluid drag rule for shells built on shaolib, which has none of its own. */
public final class FluidDrag {

    /** CBC's fluid_drag value for water. The config value is for water; other fluids scale from it. */
    private static final double CBC_WATER = 30;
    /** With the usual shell drag of 0.01 this is what CBC's own shells lose to water per tick. */
    public static final float CBC_COEFFICIENT = 0.3f;

    private static final double SAMPLE_SPACING = 0.5;
    private static final int MAX_SAMPLES = 64;

    private static final CacheQueryOptions CACHE_ONLY = CacheQueryOptions.builder()
        .sourcePolicy(QuerySourcePolicy.CACHE_ONLY).stalePolicy(StaleCachePolicy.ALLOW_STALE).build();

    private FluidDrag() {}

    /** Scales CBC's per-fluid value, so that the default setting leaves CBC's own shells unchanged. */
    public static double scaleCbcDrag(double cbcFluidDrag) {
        return cbcFluidDrag * CbcmsTweaks.CONFIG.fluidDragCoefficient.getF() / CBC_COEFFICIENT;
    }

    /**
     * Slows a projectile over the part of its last step that was in fluid. Going through the step in
     * small pieces matters because fast shells cross many blocks per tick, including the surface.
     */
    public static void apply(Level level, ProjectileInstance projectile, Vec3 start) {
        if (projectile.isEmbedded() || !projectile.isAlive())
            return;
        Vec3 step = projectile.position().subtract(start);
        int samples = samples(step);
        Vec3 pos = start;
        double speed = 1;
        for (int i = 0; i < samples; i++) {
            double loss = lossPerTick(level, pos);
            if (loss > 0)
                speed *= Math.pow(1 - loss, 1.0 / samples);
            pos = pos.add(step.scale(speed / samples));
        }
        if (speed < 1) {
            projectile.setPosition(pos);
            projectile.setVelocity(projectile.velocity().scale(speed));
        }
    }

    /** Where a path that starts outside of fluid first enters it, or null. */
    public static Vec3 findEntry(Level level, Vec3 start, Vec3 end) {
        if (lossPerTick(level, start) > 0)
            return null;
        Vec3 step = end.subtract(start);
        int samples = samples(step);
        for (int i = 1; i <= samples; i++) {
            Vec3 pos = start.add(step.scale((double) i / samples));
            if (!fluidAt(level, pos).isEmpty())
                return pos;
        }
        return null;
    }

    public static boolean isInFluid(Level level, Vec3 pos) {
        return !fluidAt(level, pos).isEmpty() || isCachedLiquid(level, pos);
    }

    public static FluidState fluidAt(Level level, Vec3 pos) {
        BlockPos block = BlockPos.containing(pos);
        // Never load chunks here: shells fly far beyond the loaded area.
        LevelChunk chunk = level.getChunkSource().getChunkNow(block.getX() >> 4, block.getZ() >> 4);
        if (chunk == null)
            return Fluids.EMPTY.defaultFluidState();
        FluidState fluid = chunk.getFluidState(block);
        return fluid.isEmpty() || pos.y > block.getY() + fluid.getHeight(level, block)
            ? Fluids.EMPTY.defaultFluidState() : fluid;
    }

    private static int samples(Vec3 step) {
        return Math.clamp((int) Math.ceil(step.length() / SAMPLE_SPACING), 1, MAX_SAMPLES);
    }

    /** Fraction of speed lost per tick at this position; 0 outside of fluid. */
    private static double lossPerTick(Level level, Vec3 pos) {
        double coefficient = CbcmsTweaks.CONFIG.fluidDragCoefficient.getF();
        FluidState fluid = fluidAt(level, pos);
        if (fluid.isEmpty())
            return isCachedLiquid(level, pos) ? coefficient : 0;
        double cbc = FluidDragHandler.getFluidDrag(fluid);
        return Math.min(0.95, cbc > 0 ? coefficient * cbc / CBC_WATER : coefficient);
    }

    /** Unloaded chunks: shaolib keeps a rough copy of the terrain and flies shells through that. */
    private static boolean isCachedLiquid(Level level, Vec3 pos) {
        BlockPos block = BlockPos.containing(pos);
        if (!(level instanceof ServerLevel server)
            || level.getChunkSource().getChunkNow(block.getX() >> 4, block.getZ() >> 4) != null)
            return false;
        return ShaolibCache.view(server).map(view -> view.block(block, CACHE_ONLY))
            .flatMap(CacheBlockSample::summary).filter(s -> s == BlockSummary.LIQUID).isPresent();
    }
}
