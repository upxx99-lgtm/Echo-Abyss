package dev.echoabyss;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** The guardian of the central island: an Ender Dragon that also shoots sound waves. */
public class EchoDragon extends EnderDragon {
    private final ServerBossEvent bossEvent;
    private int blastCooldown = 100;

    public EchoDragon(EntityType<? extends EnderDragon> type, Level level) {
        super(type, level);
        this.bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), Component.translatable("entity.echo_abyss.echo_dragon"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level) || this.isDeadOrDying()) {
            return;
        }
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

        // open Echo Crystals heal the dragon (cover them with wool to stop it)
        if (this.tickCount % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
            net.minecraft.core.BlockPos crystal = EchoCrystals.nearestOpen(level, this.position(), 160.0);
            if (crystal != null) {
                this.heal(1.0F);
                EchoCrystals.beam(level, crystal, this.position().add(0.0, 2.0, 0.0));
            }
        }

        this.blastCooldown--;
        if (this.blastCooldown > 0) {
            return;
        }
        // below half health the dragon shoots twice as often
        this.blastCooldown = this.getHealth() < this.getMaxHealth() * 0.5F ? 45 : 90;
        Player target = level.getNearestPlayer(this, 60.0);
        if (target != null && !target.isSpectator() && !target.isCreative()) {
            SonicBlast.fire(level, this, target, 8.0F, true);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            AbyssRealm.onDragonDefeated(level);
        }
    }
}
