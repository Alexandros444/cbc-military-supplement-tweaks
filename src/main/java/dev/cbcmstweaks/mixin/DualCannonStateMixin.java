package dev.cbcmstweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.cainiao1053.cbcmoreshells.munitions.dual_cannon.shaolib.DualCannonState;

import dev.cbcmstweaks.UnderwaterTime;

@Mixin(value = DualCannonState.class, remap = false)
public abstract class DualCannonStateMixin implements UnderwaterTime {

    @Unique
    private int cbcms_tweaks$extraTicks;

    @Override
    public int cbcms_tweaks$getExtraTicks() {
        return this.cbcms_tweaks$extraTicks;
    }

    @Override
    public void cbcms_tweaks$setExtraTicks(int ticks) {
        this.cbcms_tweaks$extraTicks = ticks;
    }
}
