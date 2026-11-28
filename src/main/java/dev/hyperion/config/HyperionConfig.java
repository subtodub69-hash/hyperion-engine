package dev.hyperion.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class HyperionConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("HyperionConfig");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("hyperion-engine.json");

    public enum Preset { BALANCED, PERFORMANCE, MAXIMUM_PERFORMANCE, CUSTOM }
    public enum ChestRenderMode { VANILLA, SMART_BAKED, STATIC_MAXIMUM_PERF }
    public enum LeavesCullingMode { OFF, DEFAULT, FAST_NEIGHBOR, STATE_AWARE, DEPTH_AND_VERTICAL }

    public Preset preset = Preset.BALANCED;
    public boolean enableImmediateBatching = true;
    public boolean enableEntityCulling = true;
    public int entityCullingTraceDistance = 64;
    public boolean enableMoreCulling = true;
    public LeavesCullingMode leavesCulling = LeavesCullingMode.STATE_AWARE;
    public boolean cullItemFrameThreeFaces = true;
    public boolean cullSignText = true;
    public ChestRenderMode chestRenderMode = ChestRenderMode.SMART_BAKED;

    public boolean enableParticleCulling = true;
    public boolean enableParticleBatching = true;
    public boolean disablePotionParticles = false;
    public Map<String, Float> particleSpawnRates = new HashMap<>();

    public boolean enableConcurrentChunks = true;
    public int chunkWorkerThreads = 0;
    public boolean enableGameLogicOptimizations = true;
    public boolean enableScalableLighting = true;
    public boolean enableMemoryDeduplication = true;

    public boolean cacheLightmap = true;
    public boolean optimizeSkyColor = true;
    public boolean optimizeDebugRenderer = true;

    public boolean enableXpMerging = true;
    public double xpMergeRadius = 1.5;
    public int xpMergeIntervalTicks = 5;
    public boolean xpInstantPickup = false;

    public boolean enableNetworkFlushConsolidation = true;
    public boolean enableHighPlayerScalability = true;
    public boolean enableFastIpPing = true;

    public boolean enableDynamicFps = true;
    public int unfocusedFpsLimit = 15;
    public int hiddenFpsLimit = 1;
    public int idleFpsLimit = 10;
    public int idleTimeoutSeconds = 300;
    public int batteryFpsLimit = 30;
    public boolean muteAudioWhenUnfocused = false;
    public boolean pauseToastsWhenUnfocused = true;

    private static HyperionConfig instance;

    public static HyperionConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    public static HyperionConfig load() {
        HyperionConfig cfg = new HyperionConfig();
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                HyperionConfig loaded = GSON.fromJson(reader, HyperionConfig.class);
                if (loaded != null) cfg = loaded;
            } catch (Exception e) {
                LOGGER.error("Failed to read config, using defaults.", e);
            }
        }
        cfg.applyPresetIfNotCustom();
        cfg.validate();
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to save config.", e);
        }
    }

    public void applyPresetIfNotCustom() {
        switch (preset) {
            case BALANCED -> {
                chestRenderMode = ChestRenderMode.SMART_BAKED;
                leavesCulling = LeavesCullingMode.STATE_AWARE;
                xpInstantPickup = false;
                unfocusedFpsLimit = 15;
            }
            case PERFORMANCE -> {
                chestRenderMode = ChestRenderMode.SMART_BAKED;
                leavesCulling = LeavesCullingMode.FAST_NEIGHBOR;
                xpInstantPickup = true;
                unfocusedFpsLimit = 10;
            }
            case MAXIMUM_PERFORMANCE -> {
                chestRenderMode = ChestRenderMode.STATIC_MAXIMUM_PERF;
                leavesCulling = LeavesCullingMode.DEPTH_AND_VERTICAL;
                xpInstantPickup = true;
                unfocusedFpsLimit = 5;
                hiddenFpsLimit = 1;
            }
            case CUSTOM -> {}
        }
    }

    public void validate() {
        entityCullingTraceDistance = Math.clamp(entityCullingTraceDistance, 16, 256);
        xpMergeRadius = Math.clamp(xpMergeRadius, 0.5, 8.0);
        xpMergeIntervalTicks = Math.clamp(xpMergeIntervalTicks, 1, 100);
        unfocusedFpsLimit = Math.clamp(unfocusedFpsLimit, 1, 260);
        hiddenFpsLimit = Math.clamp(hiddenFpsLimit, 1, 60);
        idleFpsLimit = Math.clamp(idleFpsLimit, 1, 260);
        idleTimeoutSeconds = Math.clamp(idleTimeoutSeconds, 10, 3600);
        batteryFpsLimit = Math.clamp(batteryFpsLimit, 5, 260);
        if (chunkWorkerThreads < 0) chunkWorkerThreads = 0;
        particleSpawnRates.replaceAll((id, rate) -> rate == null ? 1.0f : Math.clamp(rate, 0.0f, 1.0f));
    }
}