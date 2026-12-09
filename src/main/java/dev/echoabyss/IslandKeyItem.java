package dev.echoabyss;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Given after the Echo Dragon dies. Right click in the Abyss: travel to the outer islands (sneak = bell side). */
public class IslandKeyItem extends Item {
    private final Map<UUID, Long> lastUse = new HashMap<>();

    public IslandKeyItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel) || !(user instanceof ServerPlayer player)) {
            return InteractionResult.PASS;
        }
        if (!serverLevel.dimension().equals(AbyssKeyItem.ABYSS)) {
            return InteractionResult.FAIL;
        }
        long now = serverLevel.getGameTime();
        Long last = this.lastUse.get(player.getUUID());
        if (last != null && now >= last && now - last < 100) {
            return InteractionResult.FAIL;
        }
        this.lastUse.put(player.getUUID(), now);
        AbyssRealm.travelToOuterIslands(serverLevel, player, !player.isShiftKeyDown());
        return InteractionResult.SUCCESS;
    }
}
