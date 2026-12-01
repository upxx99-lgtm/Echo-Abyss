package dev.echoabyss;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** A sound wave shot at a target: damage, a stun, and (for the dragon) blindness. */
public final class SonicBlast {
    private SonicBlast() {
    }

    public static void fire(ServerLevel level, LivingEntity source, LivingEntity target, float damage, boolean blind) {
        Vec3 from = source.getEyePosition();
        Vec3 to = target.getEyePosition();
        Vec3 delta = to.subtract(from);
        double length = delta.length();
        if (length < 0.5) {
            return;
        }
        Vec3 step = delta.scale(1.0 / length);
        int i = 0;
        for (double d = 1.0; d < length; d += 0.8) {
            Vec3 p = from.add(step.scale(d));
            level.sendParticles(ModParticles.ECHO_RING, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            if (i % 4 == 0) {
                level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
            i++;
        }
        level.playSound((Player) null, from.x, from.y, from.z, ModSounds.ECHO_WAVE, SoundSource.HOSTILE, 2.0F, 0.8F);
        target.hurtServer(level, level.damageSources().sonicBoom(source), damage);
        stun(target, blind);
        SoundWaves.emit(level, target.position(), 10.0);
    }

    /** Finds an effect by any of its names, so a renamed constant does not break the build. */
    @SuppressWarnings("unchecked")
    private static Holder<MobEffect> effect(String... names) {
        for (String name : names) {
            try {
                return (Holder<MobEffect>) MobEffects.class.getField(name).get(null);
            } catch (ReflectiveOperationException e) {
                // try the next name
            }
        }
        throw new IllegalStateException("No mob effect found: " + names[0]);
    }

    /** Stun: heavy slowness, nausea, weakness and slow digging. Blind adds Blindness and Darkness. */
    public static void stun(LivingEntity target, boolean blind) {
        target.addEffect(new MobEffectInstance(effect("SLOWNESS", "MOVEMENT_SLOWDOWN"), 70, 3));
        target.addEffect(new MobEffectInstance(effect("NAUSEA", "CONFUSION"), 120, 0));
        target.addEffect(new MobEffectInstance(effect("WEAKNESS"), 100, 1));
        target.addEffect(new MobEffectInstance(effect("MINING_FATIGUE", "DIG_SLOWDOWN"), 100, 1));
        if (blind) {
            target.addEffect(new MobEffectInstance(effect("BLINDNESS"), 60, 0));
            target.addEffect(new MobEffectInstance(effect("DARKNESS"), 200, 0));
        }
    }
}
