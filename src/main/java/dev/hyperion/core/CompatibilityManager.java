package dev.hyperion.core;

import dev.hyperion.config.HyperionConfig;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CompatibilityManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("HyperionCompat");
    private static boolean sodiumLoaded;
    private static boolean irisLoaded;

    public static void init() {
        FabricLoader loader = FabricLoader.getInstance();
        sodiumLoaded = loader.isModLoaded("sodium");
        irisLoaded = loader.isModLoaded("iris");
        LOGGER.info("Compatibility scan -> Sodium: {}, Iris: {}", sodiumLoaded, irisLoaded);
    }

    public static boolean isSodiumLoaded() { return sodiumLoaded; }
    public static boolean isIrisLoaded() { return irisLoaded; }

    public static boolean shouldUseCustomParticleVertexPipeline() {
        return !sodiumLoaded && HyperionConfig.get().enableParticleBatching;
    }

    public static HyperionConfig.ChestRenderMode getEffectiveChestMode() {
        return HyperionConfig.get().chestRenderMode;
    }
}