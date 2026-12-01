package dev.echoabyss;

import java.util.EnumSet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** The Ringing Guardian ("Звонкий страж"): hovers and shoots weak sound waves that stun (no blindness). */
public class EchoBlaze extends Blaze {
    public EchoBlaze(EntityType<? extends Blaze> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(4, new WaveAttackGoal(this));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0, 0.0F));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    private static class WaveAttackGoal extends Goal {
        private final EchoBlaze mob;
        private int cooldown = 40;

        WaveAttackGoal(EchoBlaze mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.mob.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.mob.getTarget();
            if (target == null) {
                return;
            }
            this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distSq = this.mob.distanceToSqr(target);
            if (distSq > 64.0) {
                this.mob.getMoveControl().setWantedPosition(target.getX(), target.getY() + 2.0, target.getZ(), 1.0);
            }
            this.cooldown--;
            if (this.cooldown <= 0 && distSq < 900.0 && this.mob.getSensing().hasLineOfSight(target)
                && this.mob.level() instanceof ServerLevel level) {
                this.cooldown = 70;
                // weaker than the dragon, and it only stuns
                SonicBlast.fire(level, this.mob, target, 4.0F, false);
            }
        }
    }
}
