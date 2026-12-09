package dev.echoabyss;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** An Eye of Ender tuned by the Echo Bell. Put 12 of them into Echo portal frames. */
public class EchoEyeItem extends Item {
    public EchoEyeItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModItems.ECHO_PORTAL_FRAME) || state.getValue(BlockStateProperties.EYE)) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        serverLevel.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.EYE, true));
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player == null || !player.isCreative()) {
            stack.shrink(1);
        }
        serverLevel.playSound((Player) null, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, ModSounds.ECHO_BELL, SoundSource.BLOCKS, 1.0F, 1.6F);
        serverLevel.sendParticles(ModParticles.ECHO_SPARK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.2, 0.1, 0.2, 0.02);
        EchoPortalFrameBlock.tryOpenPortal(serverLevel, pos);
        return InteractionResult.SUCCESS;
    }
}
