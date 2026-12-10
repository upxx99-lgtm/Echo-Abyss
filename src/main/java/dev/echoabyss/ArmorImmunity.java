package dev.echoabyss;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** A full set of Echo armor makes the wearer immune to the Echo Dragon's attacks. */
public final class ArmorImmunity {
    private ArmorImmunity() {
    }

    public static boolean wearsFullSet(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ECHO_HELMET)
            && entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ECHO_CHESTPLATE)
            && entity.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.ECHO_LEGGINGS)
            && entity.getItemBySlot(EquipmentSlot.FEET).is(ModItems.ECHO_BOOTS);
    }

    public static void initialize() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            boolean fromDragon = source.getEntity() instanceof EchoDragon || source.getDirectEntity() instanceof EchoDragon;
            return !(fromDragon && wearsFullSet(entity));
        });
    }
}
