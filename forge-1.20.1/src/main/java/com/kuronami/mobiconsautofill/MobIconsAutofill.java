package com.kuronami.mobiconsautofill;

import com.kuronami.mobiconsautofill.command.MobIconFillCommand;
import com.kuronami.mobiconsautofill.config.IconFillConfig;
import com.kuronami.mobiconsautofill.xaero.IconFillService;
import com.kuronami.mobiconsautofill.xaero.XaeroIconAtlasSource;
import com.mojang.logging.LogUtils;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Client-only add-on for Xaero's Minimap. It never runs on a dedicated server:
 * the mod entry point is client-dist only and its Mixin config is a client one.
 */
@Mod(MobIconsAutofill.MODID)
public final class MobIconsAutofill {
    public static final String MODID = "mob_icons_autofill_xaeros";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MobIconsAutofill() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, IconFillConfig.SPEC);
        modBus.addListener(this::onClientSetup);
        modBus.addListener(this::onRegisterReloadListeners);
        MinecraftForge.EVENT_BUS.addListener(MobIconFillCommand::register);
        MinecraftForge.EVENT_BUS.addListener(this::onLevelUnload);
        MinecraftForge.EVENT_BUS.addListener(this::onRenderTick);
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

    private void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            IconFillService.getInstance().onFrame();
        }
    }
}
