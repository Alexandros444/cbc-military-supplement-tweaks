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

    @Override
    public String getName() {
        return "server";
    }
}
