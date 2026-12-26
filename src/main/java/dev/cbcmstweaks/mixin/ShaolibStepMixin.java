package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.verr1.shaolib.api.projectile.ProjectileInstance;
import com.verr1.shaolib.api.projectile.motion.ProjectileMotionModel;

import dev.cbcmstweaks.FluidDrag;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** Server side of the fluid drag. Every shaolib munition moves through this method. */
@Mixin(targets = "com.verr1.shaolib.api.projectile.ProjectileServerContexts$StepServices", remap = false)
public abstract class ShaolibStepMixin {

    @WrapOperation(method = "integrateMotion", at = @At(value = "INVOKE",
        target = "Lcom/verr1/shaolib/api/projectile/motion/ProjectileMotionModel;integrate(Lcom/verr1/shaolib/api/projectile/ProjectileInstance;D)V"))
    private void cbcms_tweaks$fluidDrag(ProjectileMotionModel model, ProjectileInstance projectile, double dt, Operation<Void> original) {
        Vec3 start = projectile.position();
        original.call(model, projectile, dt);
        ServerLevel level = ServerLifecycleHooks.getCurrentServer().getLevel(
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(projectile.dimensionId())));
        if (level != null)
            FluidDrag.apply(level, projectile, start);
    }
}
