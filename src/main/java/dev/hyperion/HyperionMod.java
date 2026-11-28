package dev.hyperion;

import dev.hyperion.config.HyperionConfig;
import dev.hyperion.core.CompatibilityManager;
import dev.hyperion.core.HyperionTaskScheduler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HyperionMod implements ModInitializer {
    public static final String MOD_ID = "hyperion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        HyperionConfig.get();
        CompatibilityManager.init();
        HyperionTaskScheduler.get();
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> HyperionTaskScheduler.get().shutdown());
        LOGGER.info("Hyperion Performance Engine (Common/Server) initialized.");
    }
}