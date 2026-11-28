package dev.hyperion.client.cache;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class RenderCacheManager {
    private static boolean lightmapDirty = true;
    private static double lastGamma = Double.NaN;
    private static float lastNightVision = Float.NaN;
    private static float lastDarkness = Float.NaN;
    private static float lastSkyDarken = Float.NaN;
    private static int lastDimensionHash = 0;

    private static boolean skyColorDirty = true;
    private static int lastChunkX = Integer.MIN_VALUE;
    private static int lastChunkZ = Integer.MIN_VALUE;

    private RenderCacheManager() {}

    public static void invalidateAll() { lightmapDirty = true; skyColorDirty = true; }
    public static void invalidateLightmap() { lightmapDirty = true; }
    public static void invalidateSkyColor() { skyColorDirty = true; }

    public static boolean shouldRecalculateLightmap(
            double gamma, float nightVision, float darkness, float skyDarken, int dimensionHash) {
        if (lightmapDirty || Double.compare(gamma, lastGamma) != 0
                || Float.compare(nightVision, lastNightVision) != 0
                || Float.compare(darkness, lastDarkness) != 0
                || Float.compare(skyDarken, lastSkyDarken) != 0
                || dimensionHash != lastDimensionHash) {
            lastGamma = gamma; lastNightVision = nightVision;
            lastDarkness = darkness; lastSkyDarken = skyDarken;
            lastDimensionHash = dimensionHash;
            lightmapDirty = false;
            return true;
        }
        return false;
    }

    public static boolean shouldRecalculateSkyColor(int chunkX, int chunkZ) {
        if (skyColorDirty || chunkX != lastChunkX || chunkZ != lastChunkZ) {
            lastChunkX = chunkX; lastChunkZ = chunkZ;
            skyColorDirty = false;
            return true;
        }
        return false;
    }
}