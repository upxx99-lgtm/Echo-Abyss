package dev.echoabyss;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** A mace (keeps the smash attack) with better damage and speed than the vanilla mace. */
public class BellMaceItem extends MaceItem {
    private static final Identifier DAMAGE_ID = EchoAbyss.id("bell_mace_damage");
    private static final Identifier SPEED_ID = EchoAbyss.id("bell_mace_speed");

    public BellMaceItem(Item.Properties properties) {
        super(properties);
    }

    /** Hit with the bell mace: the target is thrown up and a sound wave rings out. */
    public static void registerHitEffects() {
        net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel
                && !player.isSpectator()
                && player.getMainHandItem().getItem() instanceof BellMaceItem
                && entity instanceof net.minecraft.world.entity.LivingEntity target
                && player.getAttackStrengthScale(0.5F) > 0.9F) {
                target.setDeltaMovement(target.getDeltaMovement().add(0.0, 0.9, 0.0));
                target.hurtMarked = true;
                SonicBlast.stun(target, true);
                net.minecraft.world.phys.Vec3 at = target.position();
                SoundWaves.emit(serverLevel, at, 10.0);
                serverLevel.sendParticles(ModParticles.ECHO_RING, at.x, at.y + 0.2, at.z, 12, 0.6, 0.1, 0.6, 0.02);
                serverLevel.playSound((net.minecraft.world.entity.player.Player) null, at.x, at.y, at.z, ModSounds.ECHO_BELL, net.minecraft.sounds.SoundSource.PLAYERS, 1.2F, 0.6F);
            }
            return net.minecraft.world.InteractionResult.PASS;
        });
    }

    public static ItemAttributeModifiers attributes() {
        return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(DAMAGE_ID, 9.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(SPEED_ID, -3.1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .build();
    }
}
