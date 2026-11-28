package dev.hyperion.client;

import dev.hyperion.HyperionMod;
import dev.hyperion.client.fps.DynamicFpsController;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class HyperionClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DynamicFpsController.init();
        HyperionMod.LOGGER.info("Hyperion Performance Engine (Client) initialized.");
    }
}