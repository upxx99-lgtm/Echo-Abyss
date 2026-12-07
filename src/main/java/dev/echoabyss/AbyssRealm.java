package dev.echoabyss;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Rules of the Echo Abyss dimension.
 * The Echo Dragon lives on the central island; until it dies nobody can leave the central area.
 * When it dies a glowing pad appears in the middle of the island. Stand on it for 3 seconds
 * to travel to the outer islands (sneak for the bell side, otherwise the echo side).
 */
public final class AbyssRealm {
    private static final ResourceKey<Level> ABYSS = ResourceKey.create(Registries.DIMENSION, EchoAbyss.id("echo_abyss"));
    private static final double HOLD_RADIUS = 200.0;
    private static final Map<UUID, Integer> GATE_TIMERS = new HashMap<>();
    private static boolean cleared = false;

    private AbyssRealm() {
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(AbyssRealm::onServerTick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            cleared = false;
            GATE_TIMERS.clear();
        });
    }

    public static void onServerTick(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            tick(level);
        }
    }

    private static List<ServerPlayer> playersIn(ServerLevel level) {
        List<ServerPlayer> result = new ArrayList<>();
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            if (player.level() == level) {
                result.add(player);
            }
        }
        return result;
    }

    private static BlockPos centerTop(ServerLevel level) {
        // the top block of the column at 0,0
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.ZERO).below();
    }

    private static boolean isCleared(ServerLevel level) {
        if (!cleared && level.getBlockState(centerTop(level)).is(ModItems.ECHO_GLOW)) {
            cleared = true;
        }
        return cleared;
    }

    private static void tick(ServerLevel level) {
        if (!level.dimension().equals(ABYSS) || level.getGameTime() % 20 != 0) {
            return;
        }
        List<ServerPlayer> players = playersIn(level);
        if (players.isEmpty()) {
            return;
        }
        if (isCleared(level)) {
            gate(level, players);
        } else {
            ensureDragon(level, players);
            holdPlayers(level, players);
        }
    }

    private static void ensureDragon(ServerLevel level, List<ServerPlayer> players) {
        boolean near = false;
        for (ServerPlayer player : players) {
            if (Math.abs(player.getX()) < 250 && Math.abs(player.getZ()) < 250) {
                near = true;
            }
        }
        if (!near) {
            return;
        }
        AABB box = new AABB(-400, -64, -400, 400, 448, 400);
        if (!level.getEntitiesOfClass(EchoDragon.class, box).isEmpty()) {
            return;
        }
        Entity dragon = ModEntities.ECHO_DRAGON.create(level, EntitySpawnReason.TRIGGERED);
        if (dragon == null) {
            return;
        }
        BlockPos spot = centerTop(level).above(40);
        dragon.setPos(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
        level.addFreshEntity(dragon);
    }

    private static void holdPlayers(ServerLevel level, List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            if (player.isSpectator()) {
                continue;
            }
            if (Math.hypot(player.getX(), player.getZ()) > HOLD_RADIUS) {
                Vec3 back = Vec3.atCenterOf(centerTop(level).above());
                player.teleport(new TeleportTransition(level, back, Vec3.ZERO, player.getYRot(), player.getXRot(), TeleportTransition.DO_NOTHING));
                player.sendSystemMessage(Component.translatable("message.echo_abyss.dragon_blocks"));
            }
        }
    }

    /** Called when the dragon dies: builds the gate pad in the middle of the island. */
    public static void onDragonDefeated(ServerLevel level) {
        BlockPos top = centerTop(level);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean center = dx == 0 && dz == 0;
                level.setBlockAndUpdate(top.offset(dx, 0, dz), (center ? ModItems.ECHO_GLOW : ModItems.ECHO_BRICKS).defaultBlockState());
            }
        }
        cleared = true;
    }

    private static void gate(ServerLevel level, List<ServerPlayer> players) {
        BlockPos top = centerTop(level);
        level.sendParticles(ModParticles.ECHO_WISP, top.getX() + 0.5, top.getY() + 1.2, top.getZ() + 0.5, 12, 1.2, 0.6, 1.2, 0.02);
        for (ServerPlayer player : players) {
            boolean onPad = Math.abs(player.getX() - (top.getX() + 0.5)) <= 2.5
                && Math.abs(player.getZ() - (top.getZ() + 0.5)) <= 2.5
                && player.getY() >= top.getY() + 0.9 && player.getY() <= top.getY() + 3.0;
            if (!onPad || player.isSpectator()) {
                GATE_TIMERS.remove(player.getUUID());
                continue;
            }
            int seconds = GATE_TIMERS.merge(player.getUUID(), 1, Integer::sum);
            if (seconds >= 3) {
                GATE_TIMERS.remove(player.getUUID());
                travelToOuterIslands(level, player, !player.isShiftKeyDown());
            }
        }
    }

    private static void travelToOuterIslands(ServerLevel level, ServerPlayer player, boolean echoSide) {
        int sign = echoSide ? 1 : -1;
        Vec3 target = null;
        for (int i = 0; i < 64 && target == null; i++) {
            int x = sign * (1100 + (i % 8) * 80);
            int z = 1100 + (i / 8) * 80;
            int y = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).getY();
            if (y > 5) {
                target = new Vec3(x + 0.5, y, z + 0.5);
            }
        }
        if (target == null) {
            // no island found: make a small platform
            int x = sign * 1200;
            int z = 1200;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    level.setBlockAndUpdate(new BlockPos(x + dx, 79, z + dz), ModItems.ECHO_STONE.defaultBlockState());
                }
            }
            target = new Vec3(x + 0.5, 80, z + 0.5);
        }
        level.playSound((Player) null, player.getX(), player.getY(), player.getZ(), ModSounds.ECHO_PORTAL, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.teleport(new TeleportTransition(level, target, Vec3.ZERO, player.getYRot(), player.getXRot(), TeleportTransition.DO_NOTHING));
        player.sendSystemMessage(Component.translatable(echoSide ? "message.echo_abyss.gate_echo" : "message.echo_abyss.gate_bell"));
    }
}
