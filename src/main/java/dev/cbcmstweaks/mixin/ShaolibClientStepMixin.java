package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.verr1.shaolib.api.projectile.ProjectileInstance;
import com.verr1.shaolib.projectile.client.ClientProjectileBehavior;
import com.verr1.shaolib.projectile.client.ClientProjectileBehaviors;
import com.verr1.shaolib.projectile.client.ClientProjectileContext;
import com.verr1.shaolib.projectile.client.ClientProjectileState;

import dev.cbcmstweaks.FluidDrag;
import net.minecraft.world.phys.Vec3;

/** Clients predict shell movement themselves, so they need the same drag or shells jitter in water. */
@Mixin(value = ClientProjectileBehaviors.class, remap = false)
public abstract class ShaolibClientStepMixin {

    @WrapOperation(method = "tickUnchecked", at = @At(value = "INVOKE",
        target = "Lcom/verr1/shaolib/projectile/client/ClientProjectileBehavior;tick(Lcom/verr1/shaolib/projectile/client/ClientProjectileContext;Lcom/verr1/shaolib/api/projectile/ProjectileInstance;Lcom/verr1/shaolib/projectile/client/ClientProjectileState;)V"))
    private static void cbcms_tweaks$fluidDrag(ClientProjectileBehavior<?> behavior, ClientProjectileContext context,
                                               ProjectileInstance projectile, ClientProjectileState state, Operation<Void> original) {
        Vec3 start = projectile.position();
        original.call(behavior, context, projectile, state);
        FluidDrag.apply(context.level(), projectile, start);
    }
}
