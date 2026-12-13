package dev.echoabyss;

import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModItems {
	// ---- tags (the files are in data/echo_abyss/tags) ----
	public static final TagKey<Block> INCORRECT_FOR_ECHO_TOOL = TagKey.create(Registries.BLOCK, EchoAbyss.id("incorrect_for_echo_tool"));
	public static final TagKey<Item> REPAIRS_ECHO_GEAR = TagKey.create(Registries.ITEM, EchoAbyss.id("repairs_echo_gear"));
	public static final TagKey<Item> REPAIRS_ECHO_KEY = TagKey.create(Registries.ITEM, EchoAbyss.id("repairs_echo_key"));

	// ---- material for the Echo tools (a bit stronger than netherite) ----
	public static final ToolMaterial ECHO_MATERIAL = new ToolMaterial(
		INCORRECT_FOR_ECHO_TOOL, // incorrect blocks for drops (empty tag: mines everything)
		3200, // durability
		11.0F, // speed
		6.0F, // attack damage bonus
		20, // enchantment value
		REPAIRS_ECHO_GEAR // repair items
	);

	// ---- wave items ----
	public static final Item TUNING_FORK = register("tuning_fork",
		p -> new WaveItem(p, 24.0, 0.0, 100, ModSounds.ECHO_FORK, 1.0F, ModEntities.ECHO_WARDEN),
		new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));

	public static final Item ECHO_BELL = register("echo_bell", EchoBellItem::new,
		new Item.Properties().stacksTo(1).rarity(Rarity.RARE));

	// Eye of Ender tuned by the Echo Bell; opens the Echo portal
	public static final Item ECHO_ISLAND_KEY = register("echo_island_key", IslandKeyItem::new,
		new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
	public static final Item ECHO_TRIM_TEMPLATE = register("echo_armor_trim_smithing_template", props -> net.minecraft.world.item.SmithingTemplateItem.createArmorTrimTemplate(ResourceKey.create(Registries.TRIM_PATTERN, EchoAbyss.id("echo")), props), new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item BELL_TRIM_TEMPLATE = register("bell_armor_trim_smithing_template", props -> net.minecraft.world.item.SmithingTemplateItem.createArmorTrimTemplate(ResourceKey.create(Registries.TRIM_PATTERN, EchoAbyss.id("bell")), props), new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item ECHO_EYE = register("echo_eye", EchoEyeItem::new, new Item.Properties().rarity(Rarity.UNCOMMON));

	// Teleporter: has durability, every trip INTO the abyss costs 1. Repair with Echo Shards in an anvil.
	public static final Item ECHO_KEY = register("echo_key", AbyssKeyItem::new,
		new Item.Properties().durability(12).rarity(Rarity.EPIC).repairable(REPAIRS_ECHO_KEY));

	// ---- materials ----
	public static final Item BELL_CRYSTAL = register("bell_crystal", Item::new, new Item.Properties());
	public static final Item ECHO_SHARD = register("echo_shard", Item::new, new Item.Properties());
	public static final Item ECHO_INGOT = register("echo_ingot", Item::new, new Item.Properties().trimMaterial(ResourceKey.create(Registries.TRIM_MATERIAL, EchoAbyss.id("echo"))));
	public static final Item ECHO_UPGRADE_TEMPLATE = register("echo_upgrade_template", Item::new, new Item.Properties());

	// ---- ore block ----
	public static final Block ECHO_ORE = registerBlock("echo_ore", Block::new,
		BlockBehaviour.Properties.of().strength(4.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.ANCIENT_DEBRIS));

	public static final Block ECHO_BLOCK = registerBlock("echo_block", Block::new,
		BlockBehaviour.Properties.of().strength(50.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK));

	public static final Block ECHO_STONE = registerBlock("echo_stone", Block::new,
		BlockBehaviour.Properties.of().strength(3.0F, 9.0F).requiresCorrectToolForDrops().sound(SoundType.STONE));
	public static final Block DEEP_ECHO_STONE = registerBlock("deep_echo_stone", Block::new,
		BlockBehaviour.Properties.of().strength(4.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));

	// building blocks for the dungeons (like purpur and end stone bricks in End cities)
	public static final Block ECHO_PURPUR = registerBlock("echo_purpur", Block::new,
		BlockBehaviour.Properties.of().strength(1.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE));
	public static final Block ECHO_PURPUR_STAIRS = registerBlock("echo_purpur_stairs", props -> new net.minecraft.world.level.block.StairBlock(ECHO_PURPUR.defaultBlockState(), props),
		BlockBehaviour.Properties.of().strength(1.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE));
	public static final Block ECHO_PURPUR_SLAB = registerBlock("echo_purpur_slab", net.minecraft.world.level.block.SlabBlock::new,
		BlockBehaviour.Properties.of().strength(1.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE));
	public static final Block ECHO_BRICKS = registerBlock("echo_bricks", Block::new,
		BlockBehaviour.Properties.of().strength(3.0F, 9.0F).requiresCorrectToolForDrops().sound(SoundType.STONE));
	public static final Block ECHO_PILLAR = registerBlock("echo_pillar", RotatedPillarBlock::new,
		BlockBehaviour.Properties.of().strength(1.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE));
	public static final Block ECHO_GLOW = registerBlock("echo_glow", Block::new,
		BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.GLASS).lightLevel(state -> 14));

	// ---- Echo portal (like the End portal in strongholds) ----
	public static final Block ECHO_PORTAL_FRAME = registerBlock("echo_portal_frame", EchoPortalFrameBlock::new,
		BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).sound(SoundType.GLASS).lightLevel(state -> 1).noOcclusion());
	public static final Block ECHO_PORTAL = registerBlock("echo_portal", EchoPortalBlock::new,
		BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).sound(SoundType.GLASS).lightLevel(state -> 15).noOcclusion().noCollision());
	// sits on the towers around the dragon island; heals the dragon unless it is covered with wool
	public static final Block ECHO_CRYSTAL = registerBlock("echo_crystal", Block::new,
		BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).sound(SoundType.AMETHYST).lightLevel(state -> 15).noOcclusion());

	// dropped by the Echo Dragon (like the dragon head and egg in Ice and Fire)
	public static final Block ECHO_DRAGON_EGG = registerBlock("echo_dragon_egg", Block::new,
		BlockBehaviour.Properties.of().strength(3.0F, 9.0F).sound(SoundType.AMETHYST).lightLevel(state -> 6).noOcclusion(), Rarity.EPIC);
	public static final Block ECHO_DRAGON_HEAD = registerBlock("echo_dragon_head", EchoDragonHeadBlock::new,
		BlockBehaviour.Properties.of().strength(1.5F, 6.0F).sound(SoundType.BONE_BLOCK).noOcclusion(), Rarity.EPIC);

	public static final Block BELL_LOG = registerBlock("bell_log", net.minecraft.world.level.block.RotatedPillarBlock::new,
		BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.WOOD));
	public static final Block BELL_PLANKS = registerBlock("bell_planks", Block::new,
		BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD));
	public static final Block BELL_LEAVES = registerBlock("bell_leaves", Block::new,
		BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.GRASS));
	public static final Block ECHO_LOG = registerBlock("echo_log", net.minecraft.world.level.block.RotatedPillarBlock::new,
		BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.WOOD));
	public static final Block ECHO_PLANKS = registerBlock("echo_planks", Block::new,
		BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD));
	public static final Block ECHO_LEAVES = registerBlock("echo_leaves", Block::new,
		BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.GRASS));

	// ---- more building blocks, soils and saplings ----
	public static final Block ECHO_SOIL = registerBlock("echo_soil", Block::new,
		BlockBehaviour.Properties.of().strength(0.6F).sound(SoundType.GRAVEL));
	public static final Block BELL_SOIL = registerBlock("bell_soil", Block::new,
		BlockBehaviour.Properties.of().strength(0.6F).sound(SoundType.GRAVEL));
	public static final Block ECHO_BRICKS_STAIRS = registerBlock("echo_bricks_stairs", props -> new net.minecraft.world.level.block.StairBlock(ECHO_BRICKS.defaultBlockState(), props),
		BlockBehaviour.Properties.of().strength(3.0F, 9.0F).requiresCorrectToolForDrops().sound(SoundType.STONE));
	public static final Block ECHO_BRICKS_SLAB = registerBlock("echo_bricks_slab", net.minecraft.world.level.block.SlabBlock::new,
		BlockBehaviour.Properties.of().strength(3.0F, 9.0F).requiresCorrectToolForDrops().sound(SoundType.STONE));
	public static final Block ECHO_PLANKS_STAIRS = registerBlock("echo_planks_stairs", props -> new net.minecraft.world.level.block.StairBlock(ECHO_PLANKS.defaultBlockState(), props),
		BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD));
	public static final Block ECHO_PLANKS_SLAB = registerBlock("echo_planks_slab", net.minecraft.world.level.block.SlabBlock::new,
		BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD));
	public static final Block BELL_PLANKS_STAIRS = registerBlock("bell_planks_stairs", props -> new net.minecraft.world.level.block.StairBlock(BELL_PLANKS.defaultBlockState(), props),
		BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD));
	public static final Block BELL_PLANKS_SLAB = registerBlock("bell_planks_slab", net.minecraft.world.level.block.SlabBlock::new,
		BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD));
	public static final Block ECHO_SAPLING = registerBlock("echo_sapling", props -> new EchoSaplingBlock(props, "echo_tree"),
		BlockBehaviour.Properties.of().noCollision().instabreak().randomTicks().noOcclusion().sound(SoundType.GRASS));
	public static final Block BELL_SAPLING = registerBlock("bell_sapling", props -> new EchoSaplingBlock(props, "bell_tree"),
		BlockBehaviour.Properties.of().noCollision().instabreak().randomTicks().noOcclusion().sound(SoundType.GRASS));

	// ---- tools ----
	public static final Item ECHO_SWORD = register("echo_sword", Item::new, new Item.Properties().sword(ECHO_MATERIAL, 3.0F, -2.4F));
	public static final Item ECHO_PICKAXE = register("echo_pickaxe", Item::new, new Item.Properties().pickaxe(ECHO_MATERIAL, 1.0F, -2.8F));
	public static final Item ECHO_AXE = register("echo_axe", Item::new, new Item.Properties().axe(ECHO_MATERIAL, 5.0F, -3.0F));
	public static final Item ECHO_SHOVEL = register("echo_shovel", Item::new, new Item.Properties().shovel(ECHO_MATERIAL, 1.5F, -3.0F));
	public static final Item ECHO_HOE = register("echo_hoe", Item::new, new Item.Properties().hoe(ECHO_MATERIAL, -4.0F, 0.0F));
	public static final Item ECHO_SPEAR = register("echo_spear", Item::new,
		new Item.Properties().spear(ECHO_MATERIAL, 2.8F, 0.3F, 1.4F, 1.1F, 2.0F, 1.1F, 0.15F, 0.25F, 0.45F));

	// ---- spawn eggs for the mini-bosses ----
	public static final Item ECHO_WARDEN_SPAWN_EGG = register("echo_warden_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.ECHO_WARDEN));
	public static final Item BELL_WARDEN_SPAWN_EGG = register("bell_warden_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.BELL_WARDEN));

	public static final Item ECHO_BLAZE_SPAWN_EGG = register("echo_blaze_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.ECHO_BLAZE));
	public static final Item ECHO_GOLEM_SPAWN_EGG = register("echo_golem_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.ECHO_GOLEM));


	// ---- mace upgrade and the dragon egg ----
	public static final Item BELL_MACE = register("bell_mace", BellMaceItem::new,
		new Item.Properties().rarity(Rarity.EPIC).durability(900).component(DataComponents.ATTRIBUTE_MODIFIERS, BellMaceItem.attributes()));
	public static final Item ECHO_DRAGON_SPAWN_EGG = register("echo_dragon_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.ECHO_DRAGON));

	// ---- armor ----
	public static final Item ECHO_HELMET = register("echo_helmet", Item::new,
		new Item.Properties().rarity(Rarity.RARE).humanoidArmor(EchoArmorMaterial.INSTANCE, ArmorType.HELMET)
			.durability(ArmorType.HELMET.getDurability(EchoArmorMaterial.BASE_DURABILITY)));
	public static final Item ECHO_CHESTPLATE = register("echo_chestplate", Item::new,
		new Item.Properties().rarity(Rarity.RARE).humanoidArmor(EchoArmorMaterial.INSTANCE, ArmorType.CHESTPLATE)
			.durability(ArmorType.CHESTPLATE.getDurability(EchoArmorMaterial.BASE_DURABILITY)));
	public static final Item ECHO_LEGGINGS = register("echo_leggings", Item::new,
		new Item.Properties().rarity(Rarity.RARE).humanoidArmor(EchoArmorMaterial.INSTANCE, ArmorType.LEGGINGS)
			.durability(ArmorType.LEGGINGS.getDurability(EchoArmorMaterial.BASE_DURABILITY)));
	public static final Item ECHO_BOOTS = register("echo_boots", Item::new,
		new Item.Properties().rarity(Rarity.RARE).humanoidArmor(EchoArmorMaterial.INSTANCE, ArmorType.BOOTS)
			.durability(ArmorType.BOOTS.getDurability(EchoArmorMaterial.BASE_DURABILITY)));

	public static final ResourceKey<CreativeModeTab> TAB_KEY =
		ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), EchoAbyss.id("main"));

	public static final CreativeModeTab TAB = FabricCreativeModeTab.builder()
		.icon(() -> new ItemStack(TUNING_FORK))
		.title(Component.translatable("creativeTab.echo_abyss"))
		.displayItems((params, output) -> {
			output.accept(ECHO_KEY);
			output.accept(TUNING_FORK);
			output.accept(ECHO_BELL);
			output.accept(BELL_LOG);
			output.accept(BELL_PLANKS);
			output.accept(BELL_LEAVES);
			output.accept(ECHO_LOG);
			output.accept(ECHO_PLANKS);
			output.accept(ECHO_LEAVES);
			output.accept(ECHO_SAPLING);
			output.accept(BELL_SAPLING);
			output.accept(ECHO_SOIL);
			output.accept(BELL_SOIL);
			output.accept(ECHO_PLANKS_STAIRS);
			output.accept(ECHO_PLANKS_SLAB);
			output.accept(BELL_PLANKS_STAIRS);
			output.accept(BELL_PLANKS_SLAB);
			output.accept(ECHO_BRICKS_STAIRS);
			output.accept(ECHO_BRICKS_SLAB);
			output.accept(ECHO_EYE);
			output.accept(ECHO_TRIM_TEMPLATE);
			output.accept(BELL_TRIM_TEMPLATE);
			output.accept(ECHO_ISLAND_KEY);
			output.accept(ECHO_PORTAL_FRAME);
			output.accept(ECHO_CRYSTAL);
			output.accept(ECHO_PURPUR_STAIRS);
			output.accept(ECHO_PURPUR_SLAB);
			output.accept(ECHO_DRAGON_EGG);
			output.accept(ECHO_DRAGON_HEAD);
			output.accept(BELL_CRYSTAL);
			output.accept(ECHO_ORE);
			output.accept(ECHO_SHARD);
			output.accept(ECHO_INGOT);
			output.accept(ECHO_BLOCK);
			output.accept(ECHO_STONE);
			output.accept(DEEP_ECHO_STONE);
			output.accept(ECHO_PURPUR);
			output.accept(ECHO_BRICKS);
			output.accept(ECHO_PILLAR);
			output.accept(ECHO_GLOW);
			output.accept(ECHO_UPGRADE_TEMPLATE);
			output.accept(ECHO_SWORD);
			output.accept(ECHO_PICKAXE);
			output.accept(ECHO_AXE);
			output.accept(ECHO_SHOVEL);
			output.accept(ECHO_HOE);
			output.accept(ECHO_SPEAR);
			output.accept(ECHO_HELMET);
			output.accept(ECHO_CHESTPLATE);
			output.accept(ECHO_LEGGINGS);
			output.accept(ECHO_BOOTS);
			output.accept(ECHO_WARDEN_SPAWN_EGG);
			output.accept(BELL_WARDEN_SPAWN_EGG);
			output.accept(ECHO_BLAZE_SPAWN_EGG);
			output.accept(ECHO_GOLEM_SPAWN_EGG);
			output.accept(BELL_MACE);
			output.accept(ECHO_DRAGON_SPAWN_EGG);
		})
		.build();

	private ModItems() {
	}

	private static <T extends Item> T register(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, EchoAbyss.id(name));
		T item = factory.apply(properties.setId(key));
		Registry.register(BuiltInRegistries.ITEM, key, item);
		return item;
	}

	private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		return registerBlock(name, factory, properties, Rarity.COMMON);
	}

	private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties, Rarity rarity) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, EchoAbyss.id(name));
		Block block = factory.apply(properties.setId(key));
		Registry.register(BuiltInRegistries.BLOCK, key, block);
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, EchoAbyss.id(name));
		Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().rarity(rarity).setId(itemKey)));
		return block;
	}

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB_KEY, TAB);
	}
}
