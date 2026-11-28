package dev.hyperion.common.xp;

import dev.hyperion.config.HyperionConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class XpOrbMergeEngine {
    private XpOrbMergeEngine() {}

    public static void tryMergeNearby(ServerLevel level, ExperienceOrb target) {
        HyperionConfig cfg = HyperionConfig.get();
        if (!cfg.enableXpMerging || target.isRemoved()) return;

        double r = cfg.xpMergeRadius;
        AABB searchBox = target.getBoundingBox().inflate(r);
        List<ExperienceOrb> nearby = level.getEntitiesOfClass(
                ExperienceOrb.class, searchBox,
                other -> other != target && !other.isRemoved() && other.tickCount >= 1
        );
        if (nearby.isEmpty()) return;

        int totalAdded = 0;
        for (ExperienceOrb other : nearby) {
            totalAdded += other.getValue();
            other.discard();
        }
        // Applied to target via ExperienceOrbMixin accessor once Mixins are wired
    }
}
