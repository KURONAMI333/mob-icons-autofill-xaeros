package com.kuronami.mobiconsautofill;

import com.kuronami.mobiconsautofill.command.MobIconFillCommand;
import com.kuronami.mobiconsautofill.config.IconFillConfig;
import com.kuronami.mobiconsautofill.xaero.IconFillService;
import com.kuronami.mobiconsautofill.xaero.XaeroIconAtlasSource;
import com.mojang.logging.LogUtils;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.slf4j.Logger;

/**
 * Client-only add-on for Xaero's Minimap. It never runs on a dedicated server:
 * the mod entry point is client-dist only and its Mixin config is a client one.
 */
@Mod(value = MobIconsAutofill.MODID, dist = Dist.CLIENT)
public final class MobIconsAutofill {
    public static final String MODID = "mob_icons_autofill_xaeros";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MobIconsAutofill(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, IconFillConfig.SPEC);
        modBus.addListener(this::onClientSetup);
        modBus.addListener(this::onRegisterReloadListeners);
        NeoForge.EVENT_BUS.addListener(MobIconFillCommand::register);
        NeoForge.EVENT_BUS.addListener(this::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(this::onRenderFrame);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        if (!XaeroIconAtlasSource.validate()) {
            LOGGER.warn("Xaero icon atlas layout not recognised; radar icon autofill is disabled.");
        }
    }

    private void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new SimplePreparableReloadListener<Void>() {
            @Override
            protected Void prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
                return null;
            }

            @Override
            protected void apply(Void unused, ResourceManager resourceManager, ProfilerFiller profiler) {
                IconFillService.getInstance().clear();
            }
        });
    }

    private void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            IconFillService.getInstance().clear();
        }
    }

    private void onRenderFrame(RenderFrameEvent.Pre event) {
        IconFillService.getInstance().onFrame();
    }
}
