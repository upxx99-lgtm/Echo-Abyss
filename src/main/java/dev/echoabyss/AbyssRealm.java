package dev.echoabyss;

import java.util.ArrayList;
import java.util.List;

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
    /** A hidden block under the island: it is set once the dragon was created, so it is never created twice. */
    private static final BlockPos MARKER = new BlockPos(0, 1, 0);

    private AbyssRealm() {
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(AbyssRealm::onServerTick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> EchoCrystals.reset());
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
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.ZERO).below();
    }

    private static boolean isLeftover(net.minecraft.world.level.block.state.BlockState state) {
        return state.is(net.minecraft.world.level.block.Blocks.BEDROCK) || state.is(ModItems.ECHO_GLOW) || state.is(ModItems.ECHO_PORTAL)
            || state.is(ModItems.ECHO_PORTAL_FRAME) || state.is(ModItems.ECHO_DRAGON_EGG);
    }

    /** The real ground in the middle of the island (skips the portal, the egg and anything left from older versions). */
    private static BlockPos ground(ServerLevel level) {
        BlockPos pos = centerTop(level);
        while (pos.getY() > 5 && isLeftover(level.getBlockState(pos))) {
            pos = pos.below();
        }
        return pos;
    }

    /** The middle block of the exit portal, or null while there is no portal. */
    private static BlockPos portalCenter(ServerLevel level) {
        BlockPos pos = centerTop(level);
        for (int i = 0; i < 24 && pos.getY() > 1; i++) {
            BlockPos side = new BlockPos(2, pos.getY(), 0);
            if (level.getBlockState(side).is(ModItems.ECHO_PORTAL)) {
                return new BlockPos(0, pos.getY(), 0);
            }
            pos = pos.below();
        }
        return null;
    }

    private static void tick(ServerLevel level) {
        if (!level.dimension().equals(ABYSS) || level.getGameTime() % 20 != 0) {
            return;
        }
        List<ServerPlayer> players = playersIn(level);
        if (players.isEmpty()) {
            return;
        }
        removeExtraDragons(level);
        removeVanillaDragons(level);
        BlockPos portal = portalCenter(level);
        if (portal != null) {
            if (EchoCrystals.wantsRespawn(level)) {
                reopenFight(level, players, portal);
            }
        } else {
            EchoCrystals.crystals(level);
            ensureDragon(level, players);
            holdPlayers(level, players);
        }
    }

    /** Only our own dragon belongs here: any vanilla Ender Dragon is removed and ours is spawned instead. */
    private static void removeVanillaDragons(ServerLevel level) {
        boolean removed = false;
        for (net.minecraft.world.entity.boss.enderdragon.EnderDragon dragon : level.getEntitiesOfClass(net.minecraft.world.entity.boss.enderdragon.EnderDragon.class, new AABB(-600, -64, -600, 600, 448, 600))) {
            if (!(dragon instanceof EchoDragon)) {
                dragon.discard();
                removed = true;
            }
        }
        if (removed) {
            level.setBlockAndUpdate(MARKER, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        }
    }

    /** Older saves could end up with a whole flock of dragons: keep one. */
    private static void removeExtraDragons(ServerLevel level) {
        List<EchoDragon> dragons = level.getEntitiesOfClass(EchoDragon.class, new AABB(-600, -64, -600, 600, 448, 600));
        for (int i = 1; i < dragons.size(); i++) {
            dragons.get(i).discard();
        }
    }

    private static void ensureDragon(ServerLevel level, List<ServerPlayer> players) {
        boolean near = false;
        for (ServerPlayer player : players) {
            if (Math.abs(player.getX()) < 250 && Math.abs(player.getZ()) < 250) {
                near = true;
            }
        }
        if (!near || !level.getBlockState(MARKER).isAir()) {
            return;
        }
        Entity dragon = ModEntities.ECHO_DRAGON.create(level, EntitySpawnReason.TRIGGERED);
        if (dragon == null) {
            return;
        }
        level.setBlockAndUpdate(MARKER, net.minecraft.world.level.block.Blocks.BARRIER.defaultBlockState());
        BlockPos spot = centerTop(level).above(40);
        dragon.setPos(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
        level.addFreshEntity(dragon);
    }

    private static void holdPlayers(ServerLevel level, List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            if (player.isSpectator()) {
                continue;
            }
            double distance = Math.hypot(player.getX(), player.getZ());
            if (distance < 150.0) {
                player.removeTag("echo_far");
            }
            if (distance > HOLD_RADIUS && !player.getTags().contains("echo_far")) {
                Vec3 back = Vec3.atCenterOf(centerTop(level).above());
                player.teleport(new TeleportTransition(level, back, Vec3.ZERO, player.getYRot(), player.getXRot(), TeleportTransition.DO_NOTHING));
                player.sendSystemMessage(Component.translatable("message.echo_abyss.dragon_blocks"));
            }
        }
    }

    /** Called when the dragon dies: builds the exit portal (a ring of frames like in the End), the egg and the reward. */
    public static void onDragonDefeated(ServerLevel level) {
        BlockPos c = ground(level);
        buildExit(level, c);
        BlockPos eggPos = c.above(4);
        if (level.getBlockState(eggPos).isAir()) {
            level.setBlockAndUpdate(eggPos, ModItems.ECHO_DRAGON_EGG.defaultBlockState());
        }
        for (ServerPlayer player : level.players()) {
            if (Math.hypot(player.getX(), player.getZ()) < 300.0) {
                net.minecraft.world.item.ItemStack key = new net.minecraft.world.item.ItemStack(ModItems.ECHO_ISLAND_KEY);
                if (!player.getInventory().add(key)) {
                    player.drop(key, false);
                }
                player.sendSystemMessage(Component.translatable("message.echo_abyss.island_key"));
            }
        }
    }

    /** The End-style exit: a bedrock bowl, a bedrock pillar with torches in the middle and portal blocks around it. */
    private static void buildExit(ServerLevel level, BlockPos c) {
        var bedrock = net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState();
        var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                for (int dy = 1; dy <= 14; dy++) {
                    BlockPos p = c.offset(dx, dy, dz);
                    if (d <= 4.5 && isLeftover(level.getBlockState(p))) {
                        level.setBlockAndUpdate(p, air);
                    }
                }
                if (d > 4.0) {
                    continue;
                }
                if (d <= 3.5) {
                    level.setBlockAndUpdate(c.offset(dx, -1, dz), bedrock);
                    level.setBlockAndUpdate(c.offset(dx, 0, dz), d <= 2.5 ? ModItems.ECHO_PORTAL.defaultBlockState() : bedrock);
                }
            }
        }
        for (int dy = 0; dy <= 3; dy++) {
            level.setBlockAndUpdate(c.offset(0, dy, 0), bedrock);
        }
        net.minecraft.core.Direction[] sides = {net.minecraft.core.Direction.NORTH, net.minecraft.core.Direction.SOUTH, net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.WEST};
        for (net.minecraft.core.Direction side : sides) {
            level.setBlockAndUpdate(c.offset(side.getStepX(), 2, side.getStepZ()), net.minecraft.world.level.block.Blocks.WALL_TORCH.defaultBlockState()
                .setValue(net.minecraft.world.level.block.WallTorchBlock.FACING, side));
        }
    }

    /** All crystals were freed from wool: close the portal and let the dragon come back. */
    private static void reopenFight(ServerLevel level, List<ServerPlayer> players, BlockPos portal) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (level.getBlockState(portal.offset(dx, 0, dz)).is(ModItems.ECHO_PORTAL)) {
                    level.setBlockAndUpdate(portal.offset(dx, 0, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                }
            }
        }
        level.setBlockAndUpdate(MARKER, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        for (ServerPlayer player : players) {
            player.sendSystemMessage(Component.translatable("message.echo_abyss.dragon_returns"));
        }
        level.playSound((Player) null, 0.5, portal.getY() + 5.0, 0.5, ModSounds.ECHO_PORTAL, SoundSource.HOSTILE, 4.0F, 0.5F);
        ensureDragon(level, players);
    }

    public static void travelToOuterIslands(ServerLevel level, ServerPlayer player, boolean echoSide) {
        int sign = echoSide ? 1 : -1;
        Vec3 target = null;
        for (int i = 0; i < 16 && target == null; i++) {
            int x = sign * (1100 + (i % 4) * 96);
            int z = 1100 + (i / 4) * 96;
            level.getChunk(x >> 4, z >> 4);
            int y = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).getY();
            if (y > 20) {
                target = new Vec3(x + 0.5, y, z + 0.5);
            }
        }
        if (target == null) {
            // no island found: build a real platform (chunks are loaded first, otherwise the blocks would not be placed)
            int x = sign * 1200;
            int z = 1200;
            int platformY = 80;
            for (int cx = (x - 8) >> 4; cx <= (x + 8) >> 4; cx++) {
                for (int cz = (z - 8) >> 4; cz <= (z + 8) >> 4; cz++) {
                    level.getChunk(cx, cz);
                }
            }
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    if (dx * dx + dz * dz > 40) {
                        continue;
                    }
                    level.setBlockAndUpdate(new BlockPos(x + dx, platformY - 2, z + dz), ModItems.ECHO_STONE.defaultBlockState());
                    level.setBlockAndUpdate(new BlockPos(x + dx, platformY - 1, z + dz), (echoSide ? ModItems.ECHO_SOIL : ModItems.BELL_SOIL).defaultBlockState());
                    level.setBlockAndUpdate(new BlockPos(x + dx, platformY, z + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                }
            }
            target = new Vec3(x + 0.5, platformY, z + 0.5);
        }
        player.addTag("echo_far");
        level.playSound((Player) null, player.getX(), player.getY(), player.getZ(), ModSounds.ECHO_PORTAL, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.teleport(new TeleportTransition(level, target, Vec3.ZERO, player.getYRot(), player.getXRot(), TeleportTransition.DO_NOTHING));
        player.sendSystemMessage(Component.translatable(echoSide ? "message.echo_abyss.gate_echo" : "message.echo_abyss.gate_bell"));
    }
}
