package dev.echoabyss;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Right click: makes a sound wave. Ringing it four times in a row calls a boss. */
public class WaveItem extends Item {
    private static final int RINGS_NEEDED = 4;
    private static final long RING_WINDOW_TICKS = 600L;

    private final Map<UUID, Long> lastUse = new HashMap<>();
    private final Map<UUID, Long> lastRing = new HashMap<>();
    private final Map<UUID, Integer> rings = new HashMap<>();
    private final double radius;
    private final double ahead;
    private final int cooldownTicks;
    private final SoundEvent sound;
    private final float pitch;
    private final EntityType<?> summon;

    /** ahead = 0: wave at the player. ahead > 0: wave that many blocks in front (distraction). */
    public WaveItem(Item.Properties properties, double radius, double ahead, int cooldownTicks, SoundEvent sound, float pitch, EntityType<?> summon) {
        super(properties);
        this.radius = radius;
        this.ahead = ahead;
        this.cooldownTicks = cooldownTicks;
        this.sound = sound;
        this.pitch = pitch;
        this.summon = summon;
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }

        long now = serverLevel.getGameTime();
        Long last = this.lastUse.get(user.getUUID());
        if (last != null && now >= last && now - last < this.cooldownTicks) {
            return InteractionResult.FAIL;
        }
        this.lastUse.put(user.getUUID(), now);

        Vec3 origin = this.ahead > 0.0
            ? user.getEyePosition().add(user.getLookAngle().scale(this.ahead))
            : user.position();

        SoundWaves.emit(serverLevel, origin, this.radius);
        serverLevel.sendParticles(ModParticles.ECHO_NOTE, origin.x, origin.y + 0.6, origin.z, 8, 0.5, 0.5, 0.5, 0.02);
        serverLevel.playSound((Player) null, origin.x, origin.y, origin.z, this.sound, SoundSource.PLAYERS, 1.0F, this.pitch);

        if (this.summon != null) {
            this.countRing(serverLevel, user, now);
        }
        return InteractionResult.SUCCESS;
    }

    private void countRing(ServerLevel level, Player user, long now) {
        UUID id = user.getUUID();
        Long previous = this.lastRing.get(id);
        int count = (previous != null && now >= previous && now - previous <= RING_WINDOW_TICKS) ? this.rings.getOrDefault(id, 0) : 0;
        count++;
        this.lastRing.put(id, now);

        if (count < RINGS_NEEDED) {
            this.rings.put(id, count);
            user.sendOverlayMessage(Component.translatable("message.echo_abyss.ring", count, RINGS_NEEDED));
            return;
        }

        this.rings.put(id, 0);
        Entity boss = this.summon.create(level, EntitySpawnReason.TRIGGERED);
        if (boss == null) {
            return;
        }
        Vec3 spot = user.position().add(user.getLookAngle().scale(6.0));
        boss.setPos(spot.x, user.getY(), spot.z);
        level.addFreshEntity(boss);
        user.sendOverlayMessage(Component.translatable("message.echo_abyss.summon"));
    }
}
