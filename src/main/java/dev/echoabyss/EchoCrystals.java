package dev.echoabyss;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Echo Crystals stand on tall towers around the dragon island (like End crystals).
 * They cannot be broken - they are sound. While a crystal is open it heals the Echo Dragon.
 * Cover it with wool (on top and on all four sides) to silence it.
 * After the dragon is dead, uncover every crystal to call it back.
 */
public final class EchoCrystals {
    private static final int TOWERS = 8;
    private static final int RADIUS = 42;
    private static final List<BlockPos> CRYSTALS = new ArrayList<>();
    private static boolean sawCovered = false;

    private EchoCrystals() {
    }

    public static void reset() {
        CRYSTALS.clear();
        sawCovered = false;
    }

    private static int towerX(int i) {
        return (int) Math.round(Math.cos(Math.PI * 2.0 * i / TOWERS) * RADIUS);
    }

    private static int towerZ(int i) {
        return (int) Math.round(Math.sin(Math.PI * 2.0 * i / TOWERS) * RADIUS);
    }

    /** Finds the crystals (after a restart) or builds the towers the first time. */
    public static List<BlockPos> crystals(ServerLevel level) {
        if (!CRYSTALS.isEmpty()) {
            return CRYSTALS;
        }
        for (int i = 0; i < TOWERS; i++) {
            int x = towerX(i);
            int z = towerZ(i);
            for (int y = 300; y > 0; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (level.getBlockState(pos).is(ModItems.ECHO_CRYSTAL)) {
                    CRYSTALS.add(pos);
                    break;
                }
            }
        }
        if (CRYSTALS.isEmpty()) {
            buildTowers(level);
        }
        return CRYSTALS;
    }

    private static void buildTowers(ServerLevel level) {
        // like the End: obsidian cylinders of different thickness and height, a few with an iron cage
        int[] radii = {3, 4, 2, 5, 3, 6, 2, 4};
        for (int i = 0; i < TOWERS; i++) {
            int x = towerX(i);
            int z = towerZ(i);
            int r = radii[i];
            int base = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).getY();
            if (base < 5) {
                base = 64;
            }
            int top = base + 28 + (i % 4) * 9;
            for (int y = base - 3; y <= top; y++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (dx * dx + dz * dz <= r * r + r) {
                            level.setBlockAndUpdate(new BlockPos(x + dx, y, z + dz), net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState());
                        }
                    }
                }
            }
            level.setBlockAndUpdate(new BlockPos(x, top, z), net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState());
            BlockPos crystal = new BlockPos(x, top + 1, z);
            level.setBlockAndUpdate(crystal, ModItems.ECHO_CRYSTAL.defaultBlockState());
            if (i % 3 == 0) {
                // iron cage around the crystal
                for (int dy = 0; dy <= 3; dy++) {
                    for (int dx = -2; dx <= 2; dx++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                            if ((wall && dy <= 2) || dy == 3) {
                                level.setBlockAndUpdate(crystal.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.IRON_BARS.defaultBlockState());
                            }
                        }
                    }
                }
            }
            CRYSTALS.add(crystal);
        }
    }

    /** Wool on top and on the four sides = silenced. */
    public static boolean isCovered(ServerLevel level, BlockPos crystal) {
        if (!level.getBlockState(crystal.above()).is(BlockTags.WOOL)) {
            return false;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!level.getBlockState(crystal.relative(side)).is(BlockTags.WOOL)) {
                return false;
            }
        }
        return true;
    }

    /** The nearest crystal that is not covered, or null. */
    public static BlockPos nearestOpen(ServerLevel level, Vec3 from, double maxDistance) {
        BlockPos best = null;
        double bestDistance = maxDistance * maxDistance;
        for (BlockPos crystal : crystals(level)) {
            if (!level.getBlockState(crystal).is(ModItems.ECHO_CRYSTAL) || isCovered(level, crystal)) {
                continue;
            }
            double d = Vec3.atCenterOf(crystal).distanceToSqr(from);
            if (d < bestDistance) {
                bestDistance = d;
                best = crystal;
            }
        }
        return best;
    }

    /** Draws the healing beam from a crystal to the dragon. */
    public static void beam(ServerLevel level, BlockPos crystal, Vec3 to) {
        Vec3 from = Vec3.atCenterOf(crystal);
        for (int i = 0; i <= 16; i++) {
            Vec3 p = from.lerp(to, i / 16.0);
            level.sendParticles(ModParticles.ECHO_SPARK, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    /**
     * Called every second while the dragon is dead. True when the player covered some crystals
     * and has now freed all of them, which means: bring the dragon back.
     */
    public static boolean wantsRespawn(ServerLevel level) {
        List<BlockPos> list = crystals(level);
        boolean anyCovered = false;
        for (BlockPos crystal : list) {
            if (isCovered(level, crystal)) {
                anyCovered = true;
                break;
            }
        }
        if (anyCovered) {
            sawCovered = true;
            return false;
        }
        if (sawCovered) {
            sawCovered = false;
            return true;
        }
        return false;
    }
}
