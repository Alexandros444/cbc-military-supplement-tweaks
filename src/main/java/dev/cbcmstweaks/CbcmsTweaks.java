package dev.cbcmstweaks;

import org.apache.commons.lang3.tuple.Pair;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

@Mod(CbcmsTweaks.ID)
public class CbcmsTweaks {
    public static final String ID = "cbcms_tweaks";
    public static final TweaksConfig CONFIG;

    static {
        Pair<TweaksConfig, ModConfigSpec> built = new ModConfigSpec.Builder().configure(builder -> {
            TweaksConfig config = new TweaksConfig();
            config.registerAll(builder);
            return config;
        });
        CONFIG = built.getLeft();
        CONFIG.specification = built.getRight();
    }

    public CbcmsTweaks(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, CONFIG.specification);
        modBus.addListener((ModConfigEvent.Loading event) -> {
            if (event.getConfig().getSpec() == CONFIG.specification)
                CONFIG.onLoad();
        });
        modBus.addListener((ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getSpec() == CONFIG.specification)
                CONFIG.onReload();
        });
    }

    public static boolean shellsCanBounce() {
        return CONFIG.shellsCanBounce.get();
    }
}
