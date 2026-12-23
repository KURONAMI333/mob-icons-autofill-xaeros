package com.kuronami.mobiconsautofill;

import com.kuronami.mobiconsautofill.config.IconFillConfig;
import com.kuronami.mobiconsautofill.xaero.XaeroIconAtlasSource;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;

/**
 * Client-only add-on for Xaero's Minimap. The mod entry point is a client
 * entry point and the Mixin config only lists client mixins, so nothing is
 * loaded on a dedicated server.
 */
public final class MobIconsAutofill implements ClientModInitializer {
    public static final String MODID = "mob_icons_autofill_xaeros";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitializeClient() {
        IconFillConfig.load();
        if (!XaeroIconAtlasSource.validate()) {
            LOGGER.warn("Xaero icon atlas layout not recognised; radar icon autofill is disabled.");
        }
    }
}
