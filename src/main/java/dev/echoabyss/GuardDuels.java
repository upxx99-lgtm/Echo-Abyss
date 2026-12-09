package dev.echoabyss;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.AABB;

/**
 * In the Guardian Marches biome the Echo Wardens, Bell Wardens and Echo Golems are enemies
 * of each other: every two seconds a guard shoots a sound wave at the nearest guard of another kind.
 */
public final class GuardDuels {
    private static final ResourceKey<Biome> MARCHES = ResourceKey.create(Registries.BIOME, EchoAbyss.id("guardian_marches"));

    private GuardDuels() {
    }

    private static int faction(Object entity) {
        if (entity instanceof EchoWarden) {
            return 0;
        }
        if (entity instanceof BellWarden) {
            return 1;
        }
        if (entity instanceof EchoGolem) {
            return 2;
        }
        return -1;
    }

    public static void tick(ServerLevel level, LivingEntity self) {
        if (self.tickCount % 40 != 0 || !level.getBiome(self.blockPosition()).is(MARCHES)) {
            return;
        }
        int mine = faction(self);
        LivingEntity best = null;
        double bestDistance = 24.0 * 24.0;
        AABB box = self.getBoundingBox().inflate(24.0);
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, box)) {
            int theirs = faction(other);
            if (theirs < 0 || theirs == mine || !other.isAlive()) {
                continue;
            }
            double d = other.distanceToSqr(self);
            if (d < bestDistance) {
                bestDistance = d;
                best = other;
            }
        }
        if (best != null) {
            SonicBlast.fire(level, self, best, 6.0F, false);
        }
    }
}
