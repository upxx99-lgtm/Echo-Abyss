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
 * Echo Crystals on towers heal it (see EchoCrystals).
 * When it dies an exit portal opens in the middle of the island (takes you home),
 * and a glowing pad appears 30 blocks south of it. Stand on the pad for 3 seconds
 * to travel to the outer islands (sneak for the bell side, otherwise the echo side).
 * Free every crystal from wool to call the dragon back.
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
            EchoCrystals.reset();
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

    /** The top block of the outer-islands pad column (0, 30). */
    private static BlockPos padTop(ServerLevel level) {
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(0, 0, 30)).below();
        // no ground there (the island is smaller): use the height of the center instead
        return top.getY() < 5 ? new BlockPos(0, centerTop(level).getY(), 30) : top;
    }

    /** The floor of the exit portal: below the center pillar if it was already built. */
    private static BlockPos exitFloor(ServerLevel level) {
        BlockPos pos = centerTop(level);
        if (level.getBlockState(pos).is(ModItems.ECHO_GLOW) && level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.BEDROCK)) {
            pos = pos.below();
            while (level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.BEDROCK)) {
                pos = pos.below();
            }
        }
        return pos;
    }

    private static boolean isCleared(ServerLevel level) {
        if (!cleared && level.getBlockState(padTop(level)).is(ModItems.ECHO_GLOW)) {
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
            if (EchoCrystals.wantsRespawn(level)) {
                reopenFight(level, players);
            }
        } else {
            if (!level.getBlockState(exitFloor(level)).is(net.minecraft.world.level.block.Blocks.BEDROCK)) {
                setExitPortal(level, false);
            }
            EchoCrystals.crystals(level);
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

    /** Called when the dragon dies: opens the exit portal and builds the outer-islands pad. */
    public static void onDragonDefeated(ServerLevel level) {
        setExitPortal(level, true);
        BlockPos eggPos = exitFloor(level).above(5);
        if (level.getBlockState(eggPos).isAir()) {
            level.setBlockAndUpdate(eggPos, ModItems.ECHO_DRAGON_EGG.defaultBlockState());
        }
        net.minecraft.world.entity.item.ItemEntity head = new net.minecraft.world.entity.item.ItemEntity(level, 0.5, eggPos.getY() + 1.0, 0.5,
            new net.minecraft.world.item.ItemStack(ModItems.ECHO_DRAGON_HEAD));
        level.addFreshEntity(head);
        for (ServerPlayer player : level.players()) {
            if (Math.hypot(player.getX(), player.getZ()) < 300.0) {
                net.minecraft.world.item.ItemStack key = new net.minecraft.world.item.ItemStack(ModItems.ECHO_ISLAND_KEY);
                if (!player.getInventory().add(key)) {
                    player.drop(key, false);
                }
                player.sendSystemMessage(Component.translatable("message.echo_abyss.island_key"));
            }
        }
        BlockPos pad = padTop(level);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean center = dx == 0 && dz == 0;
                level.setBlockAndUpdate(pad.offset(dx, 0, dz), (center ? ModItems.ECHO_GLOW : ModItems.ECHO_BRICKS).defaultBlockState());
            }
        }
        cleared = true;
    }

    /**
     * The exit portal, like the one in the End: a brick bowl with a pillar in the middle.
     * open = true fills the ring around the pillar with portal blocks, false empties it.
     */
    private static void setExitPortal(ServerLevel level, boolean open) {
        BlockPos floor = exitFloor(level);
        net.minecraft.world.level.block.state.BlockState bedrock = net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                boolean center = dx == 0 && dz == 0;
                level.setBlockAndUpdate(floor.offset(dx, 0, dz), bedrock);
                if (edge) {
                    level.setBlockAndUpdate(floor.offset(dx, 1, dz), bedrock);
                } else if (!center) {
                    level.setBlockAndUpdate(floor.offset(dx, 1, dz), (open ? ModItems.ECHO_PORTAL : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState());
                }
            }
        }
        for (int dy = 1; dy <= 3; dy++) {
            level.setBlockAndUpdate(floor.above(dy), bedrock);
        }
        level.setBlockAndUpdate(floor.above(4), ModItems.ECHO_GLOW.defaultBlockState());
    }

    /** All crystals were freed from wool: close the portals and let the dragon come back. */
    private static void reopenFight(ServerLevel level, List<ServerPlayer> players) {
        setExitPortal(level, false);
        level.setBlockAndUpdate(padTop(level), ModItems.ECHO_BRICKS.defaultBlockState());
        cleared = false;
        for (ServerPlayer player : players) {
            player.sendSystemMessage(Component.translatable("message.echo_abyss.dragon_returns"));
        }
        level.playSound((Player) null, 0.5, exitFloor(level).getY() + 5.0, 0.5, ModSounds.ECHO_PORTAL, SoundSource.HOSTILE, 4.0F, 0.5F);
        ensureDragon(level, players);
    }

    private static void gate(ServerLevel level, List<ServerPlayer> players) {
        BlockPos top = padTop(level);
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

    public static void travelToOuterIslands(ServerLevel level, ServerPlayer player, boolean echoSide) {
        int sign = echoSide ? 1 : -1;
        Vec3 target = null;
        for (int i = 0; i < 64 && target == null; i++) {
            int x = sign * (1100 + (i % 8) * 80);
            int z = 1100 + (i / 8) * 80;
            int y = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).getY();
            if (y > 20) {
                target = new Vec3(x + 0.5, y, z + 0.5);
            }
        }
        if (target == null) {
            // no island found: make a small platform
            int x = sign * 1200;
            int z = 1200;
            int platformY = Math.max(70, centerTop(level).getY());
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    level.setBlockAndUpdate(new BlockPos(x + dx, platformY - 1, z + dz), ModItems.ECHO_STONE.defaultBlockState());
                }
            }
            target = new Vec3(x + 0.5, platformY, z + 0.5);
        }
        level.playSound((Player) null, player.getX(), player.getY(), player.getZ(), ModSounds.ECHO_PORTAL, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.teleport(new TeleportTransition(level, target, Vec3.ZERO, player.getYRot(), player.getXRot(), TeleportTransition.DO_NOTHING));
        player.sendSystemMessage(Component.translatable(echoSide ? "message.echo_abyss.gate_echo" : "message.echo_abyss.gate_bell"));
    }
}
