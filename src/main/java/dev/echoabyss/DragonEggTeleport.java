package dev.echoabyss;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

/** Click the Echo Dragon Egg and it goes straight into your inventory. */
public final class DragonEggTeleport {
    private DragonEggTeleport() {
    }

    public static void initialize() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            BlockPos pos = hit.getBlockPos();
            if (!level.getBlockState(pos).is(ModItems.ECHO_DRAGON_EGG)) {
                return InteractionResult.PASS;
            }
            if (level instanceof ServerLevel serverLevel && !player.isSpectator()) {
                net.minecraft.world.item.ItemStack egg = new net.minecraft.world.item.ItemStack(ModItems.ECHO_DRAGON_EGG);
                serverLevel.removeBlock(pos, false);
                if (!player.getInventory().add(egg)) {
                    player.drop(egg, false);
                }
                serverLevel.playSound((Player) null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ModSounds.ECHO_PORTAL, SoundSource.BLOCKS, 0.6F, 1.6F);
            }
            return InteractionResult.SUCCESS;
        });
    }
}
