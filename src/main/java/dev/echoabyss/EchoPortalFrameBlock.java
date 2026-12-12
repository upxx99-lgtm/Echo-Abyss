package dev.echoabyss;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Like the End portal frame, but for the Echo Abyss. It takes an Echo Eye instead of an Eye of Ender. */
public class EchoPortalFrameBlock extends Block {
    public EchoPortalFrameBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(BlockStateProperties.HORIZONTAL_FACING, net.minecraft.core.Direction.NORTH).setValue(BlockStateProperties.EYE, false));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.EYE);
    }

    public static boolean hasEye(BlockState state) {
        return state.is(ModItems.ECHO_PORTAL_FRAME) && state.getValue(BlockStateProperties.EYE);
    }

    /**
     * Same layout as the vanilla portal: 12 frames around an empty 3x3 square.
     * Looks for a full ring near the frame that was just filled and opens the portal inside it.
     */
    public static void tryOpenPortal(ServerLevel level, BlockPos changed) {
        for (int cx = -2; cx <= 2; cx++) {
            for (int cz = -2; cz <= 2; cz++) {
                BlockPos center = changed.offset(cx, 0, cz);
                if (isFullRing(level, center)) {
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            level.setBlockAndUpdate(center.offset(dx, 0, dz), ModItems.ECHO_PORTAL.defaultBlockState());
                        }
                    }
                    level.playSound((Player) null, center.getX() + 0.5, center.getY(), center.getZ() + 0.5, ModSounds.ECHO_PORTAL, SoundSource.BLOCKS, 2.0F, 0.8F);
                    level.sendParticles(ModParticles.ECHO_WISP, center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 0.5, 120, 1.5, 0.5, 1.5, 0.05);
                    return;
                }
            }
        }
    }

    private static boolean isFullRing(ServerLevel level, BlockPos center) {
        for (int i = -1; i <= 1; i++) {
            if (!hasEye(level.getBlockState(center.offset(i, 0, -2)))
                || !hasEye(level.getBlockState(center.offset(i, 0, 2)))
                || !hasEye(level.getBlockState(center.offset(-2, 0, i)))
                || !hasEye(level.getBlockState(center.offset(2, 0, i)))) {
                return false;
            }
        }
        return true;
    }
}
