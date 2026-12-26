package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.cainiao1053.cbcmoreshells.munitions.racked_projectile.AbstractDepthChargeProjectile;
import com.cainiao1053.cbcmoreshells.munitions.racked_projectile.FuzedRackedProjectile;

import dev.cbcmstweaks.CbcmsTweaks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.munitions.config.DimensionMunitionPropertiesHandler;
import rbasamoyai.createbigcannons.munitions.config.components.BallisticPropertiesComponent;

@Mixin(AbstractDepthChargeProjectile.class)
public abstract class DepthChargeMixin extends FuzedRackedProjectile {

    private DepthChargeMixin(EntityType<? extends FuzedRackedProjectile> type, Level level) {
        super(type, level);
    }

    /** Applied every tick, so it covers every way of launching and charges loaded from a save. */
    @Override
    public void tick() {
        this.setLifetime(CbcmsTweaks.CONFIG.depthChargeLifetime.get());
        super.tick();
    }

    /**
     * In fluid, pull down exactly as hard as the drag at the configured speed pushes back,
     * which makes that speed the terminal velocity. Mirrors AbstractDepthChargeProjectile#getDragForce.
     */
    @Override
    protected double getDefaultGravity() {
        if (this.isNoGravity() || this.level().getFluidState(this.blockPosition()).isEmpty())
            return super.getDefaultGravity();
        double speed = CbcmsTweaks.CONFIG.depthChargeSinkSpeed.getF() / 20.0;
        BallisticPropertiesComponent ballistics = this.getBallisticProperties();
        double drag = ballistics.drag()
            * (DimensionMunitionPropertiesHandler.getProperties(this.level()).dragMultiplier() + 32.0) * speed;
        if (ballistics.isQuadraticDrag())
            drag *= speed;
        return -Math.min(drag, speed);
    }
}
