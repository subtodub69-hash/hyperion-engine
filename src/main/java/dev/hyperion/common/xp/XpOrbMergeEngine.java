package dev.hyperion.common.xp;

import dev.hyperion.config.HyperionConfig;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

import java.util.List;

public final class XpOrbMergeEngine {
    private XpOrbMergeEngine() {}

    public static void tryMergeNearby(ServerWorld world, ExperienceOrbEntity target) {
        HyperionConfig cfg = HyperionConfig.get();
        if (!cfg.enableXpMerging || target.isRemoved()) return;

        double r = cfg.xpMergeRadius;
        Box searchBox = target.getBoundingBox().expand(r);
        List<ExperienceOrbEntity> nearby = world.getEntitiesByClass(
                ExperienceOrbEntity.class, searchBox,
                other -> other != target && !other.isRemoved() && other.age >= 1
        );
        if (nearby.isEmpty()) return;

        int totalAdded = 0;
        for (ExperienceOrbEntity other : nearby) {
            totalAdded += other.getValue();
            other.discard();
        }
    }
}