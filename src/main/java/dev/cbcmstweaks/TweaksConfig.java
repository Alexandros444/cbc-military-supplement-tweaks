package dev.cbcmstweaks;

import net.createmod.catnip.config.ConfigBase;

/** Server config, built on the same config classes Create uses so it gets Create's in-game screen. */
public class TweaksConfig extends ConfigBase {

    public final ConfigGroup depthCharges = group(1, "depthCharges", "Depth charge behaviour");

    public final ConfigInt depthChargeLifetime = i(240, 1, 72000, "depthChargeLifetime",
        "[in Ticks]",
        "How long a depth charge exists before it is removed. 20 ticks = 1 second.",
        "It disappears without exploding when this runs out, so set it longer than your fuze.");

    public final ConfigFloat depthChargeSinkSpeed = f(1.2f, 0, 40, "depthChargeSinkSpeed",
        "[in Blocks per Second]",
        "How fast a depth charge sinks once it is in water.");

    public final ConfigGroup shells = group(1, "shells", "Cannon shell behaviour");

    public final ConfigBool shellsCanBounce = b(false, "shellsCanBounce",
        "If shells can bounce off blocks and water.",
        "Off: no Create Big Cannons or Military Supplement shell bounces.",
        "On: each mod's own bounce rules apply, including projectilesCanBounce in the Create Big Cannons config.",
        "Bouncing bombs always skip on water.");

    public final ConfigFloat fluidDragCoefficient = f(FluidDrag.CBC_COEFFICIENT, 0, 0.95f, "fluidDragCoefficient",
        "How strongly water slows cannon shells: the part of their speed they lose per tick.",
        "0.3 matches Create Big Cannons' own shells. Lower values let shells travel further under water.",
        "At 0.3 a shell travels about 3 times its speed in blocks per tick before it only sinks.",
        "Other fluids scale with it, for example lava has twice the drag of water.");

    public final ConfigInt underwaterLifetimeBonus = i(20, 0, 1200, "underwaterLifetimeBonus",
        "[in Ticks]",
        "How much longer a dual cannon shell can exist because of time spent in water. 20 ticks = 1 second.",
        "Low values are better for performance. 0 gives shells no extra time.");

    public final ConfigFloat underwaterExplosionDamage = f(1, 0, 5, "underwaterExplosionDamage",
        "Block damage of shells that explode under water, compared to the same explosion in air.",
        "1 = same as in air, 2 = twice the explosion power. High values are slower to compute.",
        "0 = off: water absorbs explosions as usual, and ships in water take no explosion damage.",
        "Does not affect torpedoes and depth charges.");

    @Override
    public String getName() {
        return "server";
    }
}
