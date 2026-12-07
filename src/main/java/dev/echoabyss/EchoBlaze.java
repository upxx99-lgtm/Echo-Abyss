package dev.echoabyss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A hostile fire spirit of the Echo dimension. It drops Echo Fragments. */
public class EchoBlaze extends Blaze {
    private int blastCooldown = 80;

    public EchoBlaze(EntityType<? extends Blaze> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level) || this.isDeadOrDying()) {
            return;
        }
        this.blastCooldown--;
        if (this.blastCooldown > 0) {
            return;
        }
        this.blastCooldown = 80;
        Player target = level.getNearestPlayer(this, 20.0);
        if (target != null && !target.isSpectator() && !target.isCreative()) {
            SonicBlast.fire(level, this, target, 4.0F, false);
        }
    }
}
