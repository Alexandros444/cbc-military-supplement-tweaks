package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.verr1.shaolib.api.projectile.ProjectileServerContext;
import com.verr1.shaolib.api.projectile.chunkload.ProjectileChunkLoadPolicy;
import com.verr1.shaolib.api.projectile.entity.ProjectileEntityHitOptions;
import com.verr1.shaolib.api.raycast.RaycastOptions;
import com.verr1.shaolib.munitions.config.properties.CbcLikeMunitionProperties;
import com.verr1.shaolib.munitions.projectile.effects.CbcMunitionEffects;
import com.verr1.shaolib.munitions.projectile.impact.CacheImpactResolutionPolicy;
import com.verr1.shaolib.munitions.projectile.impact.MunitionImpactSweep;

import dev.cbcmstweaks.FluidDrag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import rbasamoyai.createbigcannons.network.CBCNeoForgePacket;
import rbasamoyai.createbigcannons.network.ClientboundPlayBlockHitEffectPacket;

/** Keeps the splash at the surface, which used to come from the shell hitting the water like a block. */
@Mixin(value = MunitionImpactSweep.class, remap = false)
public abstract class ShaolibSplashMixin {

    @Inject(at = @At("RETURN"), method = "sweep(Lcom/verr1/shaolib/api/projectile/ProjectileServerContext;"
        + "Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;"
        + "Lcom/verr1/shaolib/munitions/config/properties/CbcLikeMunitionProperties;"
        + "Lcom/verr1/shaolib/api/projectile/chunkload/ProjectileChunkLoadPolicy;"
        + "Lcom/verr1/shaolib/api/projectile/entity/ProjectileEntityHitOptions;"
        + "Lcom/verr1/shaolib/munitions/projectile/impact/MunitionImpactSweep$ClipHandler;"
        + "Lcom/verr1/shaolib/munitions/projectile/impact/MunitionImpactSweep$ImpactHandler;"
        + "Lcom/verr1/shaolib/munitions/projectile/impact/MunitionImpactSweep$EntityImpactHandler;"
        + "Lcom/verr1/shaolib/api/raycast/RaycastOptions;Lcom/verr1/shaolib/api/raycast/RaycastOptions;"
        + "Lcom/verr1/shaolib/munitions/projectile/impact/CacheImpactResolutionPolicy;"
        + "Lcom/verr1/shaolib/munitions/projectile/impact/MunitionImpactSweep$BlockImpactResolver;)"
        + "Lcom/verr1/shaolib/munitions/projectile/impact/MunitionImpactSweep$Result;")
    private static void cbcms_tweaks$splash(ProjectileServerContext<?> context, Vec3 start, Vec3 end, Vec3 velocity,
            CbcLikeMunitionProperties properties, ProjectileChunkLoadPolicy loadPolicy, ProjectileEntityHitOptions entityOptions,
            MunitionImpactSweep.ClipHandler onClip, MunitionImpactSweep.ImpactHandler onImpact,
            MunitionImpactSweep.EntityImpactHandler onEntityImpact, RaycastOptions broad, RaycastOptions narrow,
            CacheImpactResolutionPolicy cachePolicy, MunitionImpactSweep.BlockImpactResolver<?> resolver,
            CallbackInfoReturnable<MunitionImpactSweep.Result> cir) {
        if (!properties.effects().blockHitEffects())
            return;
        ServerLevel level = context.level();
        // The projectile's position now, not "end": it may have hit something above the surface.
        Vec3 entry = FluidDrag.findEntry(level, start, context.projectile().position());
        if (entry == null)
            return;
        PacketDistributor.sendToPlayersInDimension(level, new CBCNeoForgePacket(new ClientboundPlayBlockHitEffectPacket(
            FluidDrag.fluidAt(level, entry).createLegacyBlock(), CbcMunitionEffects.projectileEffectEntity(properties.effects()),
            false, true, entry.x, entry.y, entry.z, (float) -velocity.x, (float) -velocity.y, (float) -velocity.z)));
    }
}
