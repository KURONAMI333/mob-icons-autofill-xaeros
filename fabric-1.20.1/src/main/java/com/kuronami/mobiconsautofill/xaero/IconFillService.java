package com.kuronami.mobiconsautofill.xaero;

import com.kuronami.mobiconsautofill.MobIconsAutofill;
import com.kuronami.mobiconsautofill.config.IconFillConfig;
import com.kuronami.mobiconsautofill.generate.Bounds;
import com.kuronami.mobiconsautofill.generate.CaptureResult;
import com.kuronami.mobiconsautofill.generate.FillGuard;
import com.kuronami.mobiconsautofill.generate.EntityPortraitRenderer;
import com.kuronami.mobiconsautofill.generate.GenerationBudget;
import com.kuronami.mobiconsautofill.generate.HeadRegionSelector;
import com.kuronami.mobiconsautofill.generate.IconCache;
import com.kuronami.mobiconsautofill.generate.PendingQueue;
import com.kuronami.mobiconsautofill.generate.PortraitRasterizer;
import com.kuronami.mobiconsautofill.generate.Region;
import com.kuronami.mobiconsautofill.generate.RegionMode;
import com.kuronami.mobiconsautofill.generate.RgbaImage;
import com.kuronami.mobiconsautofill.generate.ResourceTextureSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import xaero.common.icon.XaeroIcon;
import xaero.hud.minimap.radar.icon.RadarIconManager;
import xaero.hud.minimap.radar.icon.cache.id.variant.RadarIconVariantHandler;
import xaero.hud.minimap.radar.icon.definition.RadarIconDefinitionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Decides when to stand in for Xaero's icon, and how much work to do.
 *
 * The hook only ever replaces a missing icon: null, FAILED, or an explicit DOT
 * when the config allows overriding it. A successfully drawn icon (Xaero's own
 * or a resource pack's) is returned untouched. A null result is only treated as
 * "missing" when it cannot be the one-per-frame prerender wait: either the
 * prerender slot was free this frame, or the variant handler has no variant for
 * the entity, in which case Xaero returns null before it ever tries to draw.
 */
public final class IconFillService {
    private static final IconFillService INSTANCE = new IconFillService();

    private final IconCache<String, RenderedIcon> cache = new IconCache<>(256);
    private GenerationBudget budget =
            new GenerationBudget(1, 3_000_000L, 20, System::nanoTime);
    private int configuredPerFrame = -1;
    private long configuredNanosPerFrame = -1L;
    private int configuredPerSecond = -1;
    private final FillGuard guard = new FillGuard();
    private final PendingQueue<String, LivingEntity> pending = new PendingQueue<>(64);
    private final XaeroIconAtlasSource atlas = new XaeroIconAtlasSource();
    private final ResourceTextureSource textures = new ResourceTextureSource();
    private final MobIconStats stats = new MobIconStats();

    private IconFillService() {
    }

    public static IconFillService getInstance() {
        return INSTANCE;
    }

    public static XaeroIcon onRadarIcon(Entity entity, XaeroIcon original, boolean canPrerender,
            RadarIconDefinitionManager definitions, RadarIconVariantHandler variants) {
        return INSTANCE.handle(entity, original, canPrerender, definitions, variants);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private XaeroIcon handle(Entity entity, XaeroIcon original, boolean canPrerender,
            RadarIconDefinitionManager definitions, RadarIconVariantHandler variants) {
        try {
            if (!IconFillConfig.enabled()) {
                return null;
            }
            if (!(entity instanceof LivingEntity living) || entity instanceof Player) {
                return null;
            }
            if (original != null && original != RadarIconManager.FAILED && original != RadarIconManager.DOT) {
                stats.skippedExisting++;
                return null;
            }
            if (original == RadarIconManager.DOT && !IconFillConfig.overrideExplicitDot()) {
                stats.skippedExisting++;
                return null;
            }
            Object variant = null;
            if (original == null) {
                try {
                    variant = computeVariant(definitions, variants, entity);
                } catch (Throwable ignored) {
                    stats.skippedTransient++;
                    return null;
                }
                if (!canPrerender && variant != null) {
                    stats.skippedTransient++;
                    return null;
                }
            } else if (original == RadarIconManager.DOT) {
                try {
                    variant = computeVariant(definitions, variants, entity);
                } catch (Throwable ignored) {
                }
            }
            drainPending();
            String key = EntityType.getKey(entity.getType()) + "|" + variant;
            RenderedIcon cached = cache.get(key);
            if (cached != null) {
                stats.interventions++;
                return cached.icon();
            }
            if (!guard.canAttempt(key, atlas.isFull())) {
                return null;
            }
            if (!budget.tryAcquire()) {
                pending.offer(key, living);
                return null;
            }
            XaeroIcon generated = generate(key, living);
            stats.interventions++;
            return generated;
        } catch (Throwable failure) {
            stats.exceptions++;
            guard.recordException(keyOf(entity), failure.getClass().getSimpleName());
            return null;
        }
    }

    private static String keyOf(Entity entity) {
        return EntityType.getKey(entity.getType()).toString();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object computeVariant(RadarIconDefinitionManager definitions,
            RadarIconVariantHandler variants, Entity entity) {
        EntityRenderer renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);
        return variants.getEntityVariant(
                definitions.get(EntityType.getKey(entity.getType())), entity, renderer);
    }

    private void drainPending() {
        if (pending.isEmpty() || guard.isOpen()) {
            return;
        }
        if (!budget.tryAcquire()) {
            return;
        }
        Map.Entry<String, LivingEntity> entry = pending.poll();
        if (entry == null || cache.contains(entry.getKey())
                || !guard.canAttempt(entry.getKey(), atlas.isFull())) {
            return;
        }
        generate(entry.getKey(), entry.getValue());
    }

    private XaeroIcon generate(String key, LivingEntity entity) {
        long start = System.nanoTime();
        try {
            if (atlas.isFull()) {
                return null;
            }
            Portrait portrait = renderPortrait(entity);
            if (portrait == null || portrait.image().opaqueRatio() < 0.005) {
                stats.failures++;
                guard.recordFailure(key, portrait == null ? "no geometry" : "nearly empty");
                return null;
            }
            XaeroIcon icon = atlas.issue(portrait.image());
            if (icon == null) {
                stats.failures++;
                guard.recordFailure(key, atlas.isFull() ? "atlas full" : "atlas rejected");
                return null;
            }
            cache.put(key, new RenderedIcon(icon, portrait.image().pixels().clone(),
                    portrait.vertexCount(), portrait.mode(), portrait.millis(),
                    portrait.image().opaqueRatio(), key));
            stats.generated++;
            guard.recordSuccess(key);
            if (IconFillConfig.debugLog()) {
                MobIconsAutofill.LOGGER.info("autofill {} mode={} verts={} {}{}",
                        key, portrait.mode(), portrait.vertexCount(),
                        String.format(Locale.ROOT, "%.2fms", portrait.millis()),
                        portrait.image().opaqueRatio() < 0.02 ? " (nearly empty)" : "");
            }
            return icon;
        } catch (Throwable failure) {
            stats.exceptions++;
            guard.recordException(key, failure.getClass().getSimpleName());
            if (guard.isOpen()) {
                MobIconsAutofill.LOGGER.warn(
                        "Radar icon autofill stopped after repeated failures.", failure);
            }
            return null;
        } finally {
            budget.recordElapsedNanos(System.nanoTime() - start);
        }
    }

    private Portrait renderPortrait(LivingEntity entity) {
        long start = System.nanoTime();
        CaptureResult capture = EntityPortraitRenderer.capture(entity);
        if (capture == null) {
            return null;
        }
        Bounds bounds = capture.bounds();
        Region region = HeadRegionSelector.select(capture.quads(), bounds, capture.eyeY(), capture.height());
        RgbaImage image = PortraitRasterizer.rasterize(capture.quads(), region.bounds(), textures);
        double millis = (System.nanoTime() - start) / 1_000_000.0;
        return new Portrait(image, capture.vertexCount(), region.mode(), millis);
    }

    /** Captures one entity for the test bench, bypassing cache and budget. */
    public BenchResult benchCapture(LivingEntity entity) {
        String label = EntityType.getKey(entity.getType()).toString();
        try {
            Portrait portrait = renderPortrait(entity);
            if (portrait == null) {
                return new BenchResult(label, null, 0, null, 0.0, 0.0, "no geometry captured");
            }
            return new BenchResult(label, portrait.image(), portrait.vertexCount(), portrait.mode(),
                    portrait.millis(), portrait.image().opaqueRatio(), null);
        } catch (Throwable failure) {
            return new BenchResult(label, null, 0, null, 0.0, 0.0,
                    failure.getClass().getSimpleName() + ": " + failure.getMessage());
        }
    }

    public List<RenderedIcon> cachedIcons() {
        return new ArrayList<>(cache.values());
    }

    public int cacheSize() {
        return cache.size();
    }

    public int pendingSize() {
        return pending.size();
    }

    public boolean breakerOpen() {
        return guard.isOpen();
    }

    public String statsLine() {
        String line = stats.summary(cache.size(), pending.size(), guard.isOpen());
        List<String> failed = guard.recentFailures(5);
        if (!failed.isEmpty()) {
            line += " failed=" + failed;
        }
        return line;
    }

    public void onFrame() {
        guard.tick();
        int perFrame = IconFillConfig.maxPerFrame();
        long nanosPerFrame = IconFillConfig.maxNanosPerFrame();
        int perSecond = IconFillConfig.maxPerSecond();
        if (perFrame != configuredPerFrame || nanosPerFrame != configuredNanosPerFrame
                || perSecond != configuredPerSecond) {
            budget = new GenerationBudget(perFrame, nanosPerFrame, perSecond, System::nanoTime);
            configuredPerFrame = perFrame;
            configuredNanosPerFrame = nanosPerFrame;
            configuredPerSecond = perSecond;
        }
        budget.newFrame();
    }

    public void clear() {
        cache.clear();
        pending.clear();
        textures.clear();
        atlas.clear();
        budget.newFrame();
        guard.clear();
    }

    private record Portrait(RgbaImage image, int vertexCount, RegionMode mode, double millis) {
    }

    public record BenchResult(String label, RgbaImage image, int vertexCount, RegionMode mode,
            double millis, double opaqueRatio, String error) {
    }
}
