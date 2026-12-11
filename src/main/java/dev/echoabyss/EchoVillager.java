package dev.echoabyss;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

/** A resident of the Echo Abyss villages. Its look comes from the entity type, its trades from the same. */
public class EchoVillager extends Villager {
    private boolean offersFilled = false;

    public EchoVillager(EntityType<? extends Villager> type, Level level) {
        super(type, level);
    }

    @Override
    public MerchantOffers getOffers() {
        MerchantOffers offers = super.getOffers();
        if (!this.offersFilled && !this.level().isClientSide() && offers.isEmpty()) {
            this.offersFilled = true;
            String role = BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath();
            switch (role) {
                case "echo_monk" -> {
                    add(offers, Items.EMERALD, 4, new ItemStack(ModItems.ECHO_SHARD, 3), 16, 5);
                    add(offers, Items.EMERALD, 12, new ItemStack(Items.GOLDEN_APPLE, 1), 6, 10);
                    add(offers, Items.DIAMOND, 1, new ItemStack(ModItems.ECHO_INGOT, 1), 8, 10);
                }
                case "bell_priest" -> {
                    add(offers, Items.EMERALD, 6, new ItemStack(Items.BELL, 1), 8, 10);
                    add(offers, Items.EMERALD, 16, new ItemStack(ModItems.BELL_TRIM_TEMPLATE, 1), 2, 20);
                    add(offers, Items.GOLD_INGOT, 4, new ItemStack(Items.EMERALD, 2), 12, 5);
                }
                case "echo_scholar" -> {
                    add(offers, Items.EMERALD, 1, new ItemStack(Items.BOOK, 3), 16, 2);
                    add(offers, Items.EMERALD, 8, new ItemStack(ModItems.ECHO_COMPASS, 1), 4, 15);
                    add(offers, Items.EMERALD, 5, new ItemStack(Items.BOOKSHELF, 1), 8, 10);
                }
                case "echo_smith" -> {
                    add(offers, ModItems.ECHO_INGOT, 3, new ItemStack(Items.EMERALD, 4), 12, 5);
                    add(offers, Items.EMERALD, 16, new ItemStack(ModItems.ECHO_TRIM_TEMPLATE, 1), 2, 20);
                    add(offers, Items.DIAMOND, 2, new ItemStack(Items.IRON_INGOT, 16), 8, 5);
                }
                case "spiritualist" -> {
                    add(offers, Items.EMERALD, 3, new ItemStack(Items.EXPERIENCE_BOTTLE, 2), 12, 5);
                    add(offers, Items.EMERALD, 10, new ItemStack(Items.ENDER_PEARL, 2), 8, 10);
                    add(offers, Items.EMERALD, 20, new ItemStack(ModItems.ECHO_EYE, 1), 2, 20);
                }
                default -> {
                    add(offers, Items.EMERALD, 24, new ItemStack(ModItems.ECHO_SHARD, 16), 3, 25);
                    add(offers, Items.EMERALD, 32, new ItemStack(ModItems.ECHO_KEY, 1), 1, 30);
                    add(offers, Items.DIAMOND, 3, new ItemStack(Items.ENDER_EYE, 2), 6, 15);
                }
            }
        }
        return offers;
    }

    private static void add(MerchantOffers offers, net.minecraft.world.item.Item cost, int count, ItemStack result, int maxUses, int xp) {
        offers.add(new MerchantOffer(new ItemCost(cost, count), result, maxUses, xp, 0.05F));
    }
}
