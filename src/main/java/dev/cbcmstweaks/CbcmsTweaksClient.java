package dev.cbcmstweaks;

import net.createmod.catnip.config.ui.BaseConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Adds the Config button in the mod list, opening the same screen Create uses. */
@Mod(value = CbcmsTweaks.ID, dist = Dist.CLIENT)
public class CbcmsTweaksClient {
    public CbcmsTweaksClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class,
            (mod, parent) -> new BaseConfigScreen(parent, CbcmsTweaks.ID));
    }
}
