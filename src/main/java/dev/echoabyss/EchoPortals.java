package dev.echoabyss;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Standing on an Echo portal block: in the normal worlds it takes you into the Echo Abyss,
 * inside the Abyss (the exit portal after the dragon) it takes you back home.
 */
public final class EchoPortals {
    private static final Map<UUID, Long> COOLDOWN = new HashMap<>();

    private EchoPortals() {
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(EchoPortals::onServerTick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> COOLDOWN.clear());
    }

    private static void onServerTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator() || !(player.level() instanceof ServerLevel level)) {
                continue;
            }
            long now = level.getGameTime();
            if (now % 4 != 0) {
                continue;
            }
            BlockPos feet = player.blockPosition();
            boolean onPortal = level.getBlockState(feet).is(ModItems.ECHO_PORTAL) || level.getBlockState(feet.below()).is(ModItems.ECHO_PORTAL);
            if (!onPortal) {
                continue;
            }
            Long until = COOLDOWN.get(player.getUUID());
            if (until != null && now < until && now >= until - 200) {
                continue;
            }
            COOLDOWN.put(player.getUUID(), now + 100);
            if (level.dimension().equals(AbyssKeyItem.ABYSS)) {
                AbyssKeyItem.leaveAbyss(player);
            } else {
                AbyssKeyItem.enterAbyss(player, safeReturn(level, feet));
            }
        }
    }

    /** A spot next to the portal ring, so coming back does not drop you straight into the portal again. */
    private static Vec3 safeReturn(ServerLevel level, BlockPos feet) {
        BlockPos portal = level.getBlockState(feet).is(ModItems.ECHO_PORTAL) ? feet : feet.below();
        // walk south until we leave the portal and its frame
        BlockPos pos = portal;
        for (int i = 0; i < 6; i++) {
            pos = pos.south();
            if (!level.getBlockState(pos).is(ModItems.ECHO_PORTAL) && !level.getBlockState(pos).is(ModItems.ECHO_PORTAL_FRAME)) {
                break;
            }
        }
        // stand on top of whatever is there
        for (int i = 0; i < 4 && !level.getBlockState(pos).isAir(); i++) {
            pos = pos.above();
        }
        return Vec3.atBottomCenterOf(pos);
    }
}
