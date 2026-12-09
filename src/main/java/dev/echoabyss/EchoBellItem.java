package dev.echoabyss;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Echo Bell. Throw Eyes of Ender on the ground, look at them and ring the bell once:
 * every Eye of Ender lying there turns into an Echo Eye. Otherwise it works like before.
 */
public class EchoBellItem extends WaveItem {
    public EchoBellItem(Item.Properties properties) {
        super(properties, 12.0, 12.0, 40, ModSounds.ECHO_BELL, 1.0F, ModEntities.BELL_WARDEN);
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel && tuneEyes(serverLevel, user)) {
            return InteractionResult.SUCCESS;
        }
        return super.use(level, user, hand);
    }

    private static boolean tuneEyes(ServerLevel level, Player user) {
        // the spot the player looks at, up to 6 blocks away
        Vec3 look = user.getEyePosition().add(user.getLookAngle().scale(3.0));
        AABB box = new AABB(look.x - 3.5, look.y - 3.5, look.z - 3.5, look.x + 3.5, look.y + 3.5, look.z + 3.5);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box);
        int count = 0;
        for (ItemEntity entity : items) {
            ItemStack stack = entity.getItem();
            if (stack.is(Items.ENDER_EYE)) {
                count += stack.getCount();
                entity.setItem(new ItemStack(ModItems.ECHO_EYE, stack.getCount()));
                level.sendParticles(ModParticles.ECHO_RING, entity.getX(), entity.getY() + 0.3, entity.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
            }
        }
        if (count == 0) {
            return false;
        }
        level.playSound((Player) null, user.getX(), user.getY(), user.getZ(), ModSounds.ECHO_BELL, SoundSource.PLAYERS, 1.0F, 1.4F);
        user.sendOverlayMessage(Component.translatable("message.echo_abyss.eyes_tuned", count));
        return true;
    }
}
