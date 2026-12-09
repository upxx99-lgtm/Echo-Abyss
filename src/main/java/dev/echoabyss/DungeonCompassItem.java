package dev.echoabyss;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * Right click in the Echo dimension: tells the distance and direction to the nearest dungeon.
 * It uses the same spacing, separation and salt as data/echo_abyss/worldgen/structure_set/echo_ruins.json.
 */
public class DungeonCompassItem extends Item {
    private static final int SPACING = 12;
    private static final int SEPARATION = 4;
    private static final int SALT = 1472951;
    private static final int SEARCH_REGIONS = 6;

    private final Map<UUID, Long> lastUse = new HashMap<>();

    public DungeonCompassItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }
        long now = serverLevel.getGameTime();
        Long last = this.lastUse.get(user.getUUID());
        if (last != null && now >= last && now - last < 20) {
            return InteractionResult.FAIL;
        }
        this.lastUse.put(user.getUUID(), now);

        boolean abyss = serverLevel.dimension().equals(AbyssKeyItem.ABYSS);
        // in the overworld the compass finds the Echo stronghold (the portal room)
        int spacing = abyss ? SPACING : 40;
        int separation = abyss ? SEPARATION : 12;
        int salt = abyss ? SALT : 88317211;
        if (!abyss && !serverLevel.dimension().equals(Level.OVERWORLD)) {
            user.sendOverlayMessage(Component.translatable("message.echo_abyss.compass.wrong_world"));
            return InteractionResult.SUCCESS;
        }

        long seed = serverLevel.getSeed();
        int regionX = Math.floorDiv(((int) Math.floor(user.getX())) >> 4, spacing);
        int regionZ = Math.floorDiv(((int) Math.floor(user.getZ())) >> 4, spacing);
        double best = Double.MAX_VALUE;
        double bestDx = 0.0;
        double bestDz = 0.0;
        for (int rx = regionX - SEARCH_REGIONS; rx <= regionX + SEARCH_REGIONS; rx++) {
            for (int rz = regionZ - SEARCH_REGIONS; rz <= regionZ + SEARCH_REGIONS; rz++) {
                Random random = new Random((long) rx * 341873128712L + (long) rz * 132897987541L + seed + (long) salt);
                int chunkX = rx * spacing + random.nextInt(spacing - separation);
                int chunkZ = rz * spacing + random.nextInt(spacing - separation);
                double dx = chunkX * 16.0 + 8.0 - user.getX();
                double dz = chunkZ * 16.0 + 8.0 - user.getZ();
                double distance = dx * dx + dz * dz;
                if (distance < best) {
                    best = distance;
                    bestDx = dx;
                    bestDz = dz;
                }
            }
        }

        int blocks = (int) Math.sqrt(best);
        int sector = Math.floorMod(Math.round((float) (Math.toDegrees(Math.atan2(bestDz, bestDx)) / 45.0)), 8);
        user.sendOverlayMessage(Component.translatable("message.echo_abyss.compass.found", blocks, Component.translatable("compass.echo_abyss.dir." + sector)));
        return InteractionResult.SUCCESS;
    }
}
