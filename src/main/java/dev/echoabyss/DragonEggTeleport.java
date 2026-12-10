package dev.echoabyss;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

/** Click the Echo Dragon Egg and it jumps to a nearby spot, like the dragon egg in the End. */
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
                for (int i = 0; i < 60; i++) {
                    BlockPos target = pos.offset(serverLevel.getRandom().nextInt(31) - 15, serverLevel.getRandom().nextInt(15) - 7, serverLevel.getRandom().nextInt(31) - 15);
                    if (serverLevel.getBlockState(target).isAir() && !target.equals(pos)) {
                        serverLevel.setBlockAndUpdate(target, ModItems.ECHO_DRAGON_EGG.defaultBlockState());
                        serverLevel.removeBlock(pos, false);
                        serverLevel.sendParticles(ModParticles.ECHO_WISP, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 30, 0.3, 0.3, 0.3, 0.1);
                        serverLevel.playSound((Player) null, target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, ModSounds.ECHO_PORTAL, SoundSource.BLOCKS, 0.6F, 1.6F);
                        break;
                    }
                }
            }
            return InteractionResult.SUCCESS;
        });
    }
}
