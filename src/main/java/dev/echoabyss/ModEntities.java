package dev.echoabyss;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.warden.Warden;

public final class ModEntities {
    public static final ResourceKey<EntityType<?>> ECHO_WARDEN_KEY = ResourceKey.create(Registries.ENTITY_TYPE, EchoAbyss.id("echo_warden"));
    public static final ResourceKey<EntityType<?>> BELL_WARDEN_KEY = ResourceKey.create(Registries.ENTITY_TYPE, EchoAbyss.id("bell_warden"));
    public static final ResourceKey<EntityType<?>> ECHO_BLAZE_KEY = ResourceKey.create(Registries.ENTITY_TYPE, EchoAbyss.id("echo_blaze"));
    public static final ResourceKey<EntityType<?>> ECHO_DRAGON_KEY = ResourceKey.create(Registries.ENTITY_TYPE, EchoAbyss.id("echo_dragon"));
    public static final ResourceKey<EntityType<?>> ECHO_GOLEM_KEY = ResourceKey.create(Registries.ENTITY_TYPE, EchoAbyss.id("echo_golem"));

    // Warden has 500 health and 30 damage. These are weaker, but still bosses.
    public static final EntityType<EchoWarden> ECHO_WARDEN = EntityType.Builder.of(EchoWarden::new, MobCategory.MONSTER)
        .sized(0.9F, 2.9F)
        .clientTrackingRange(16)
        .build(ECHO_WARDEN_KEY);

    public static final EntityType<BellWarden> BELL_WARDEN = EntityType.Builder.of(BellWarden::new, MobCategory.MONSTER)
        .sized(0.9F, 2.9F)
        .clientTrackingRange(16)
        .build(BELL_WARDEN_KEY);

    public static final EntityType<EchoBlaze> ECHO_BLAZE = EntityType.Builder.of(EchoBlaze::new, MobCategory.MONSTER)
        .sized(0.6F, 1.8F)
        .fireImmune()
        .clientTrackingRange(8)
        .build(ECHO_BLAZE_KEY);

    public static final EntityType<EchoGolem> ECHO_GOLEM = EntityType.Builder.of(EchoGolem::new, MobCategory.CREATURE)
        .sized(1.4F, 2.7F)
        .clientTrackingRange(10)
        .build(ECHO_GOLEM_KEY);

    public static final EntityType<EchoDragon> ECHO_DRAGON = EntityType.Builder.of(EchoDragon::new, MobCategory.MONSTER)
        .sized(16.0F, 8.0F)
        .fireImmune()
        .clientTrackingRange(10)
        .build(ECHO_DRAGON_KEY);

    public static final ResourceKey<EntityType<?>> ECHO_MONK_KEY = ResourceKey.create(Registries.ENTITY_TYPE, EchoAbyss.id("echo_monk"));
    public static final EntityType<EchoVillager> ECHO_MONK = EntityType.Builder.of(EchoVillager::new, MobCategory.MISC)
        .sized(0.6F, 1.95F)
        .clientTrackingRange(10)
        .build(ECHO_MONK_KEY);
    public static final ResourceKey<EntityType<?>> BELL_PRIEST_KEY = ResourceKey.create(Registries.ENTITY_TYPE, EchoAbyss.id("bell_priest"));
    public static final EntityType<EchoVillager> BELL_PRIEST = EntityType.Builder.of(EchoVillager::new, MobCategory.MISC)
        .sized(0.6F, 1.95F)
        .clientTrackingRange(10)
        .build(BELL_PRIEST_KEY);
    public static final ResourceKey<EntityType<?>> ECHO_SCHOLAR_KEY = ResourceKey.create(Registries.ENTITY_TYPE, EchoAbyss.id("echo_scholar"));
    public static final EntityType<EchoVillager> ECHO_SCHOLAR = EntityType.Builder.of(EchoVillager::new, MobCategory.MISC)
        .sized(0.6F, 1.95F)
        .clientTrackingRange(10)
        .build(ECHO_SCHOLAR_KEY);
    public static final ResourceKey<EntityType<?>> ECHO_SMITH_KEY = ResourceKey.create(Registries.ENTITY_TYPE, EchoAbyss.id("echo_smith"));
    public static final EntityType<EchoVillager> ECHO_SMITH = EntityType.Builder.of(EchoVillager::new, MobCategory.MISC)
        .sized(0.6F, 1.95F)
        .clientTrackingRange(10)
        .build(ECHO_SMITH_KEY);
    public static final ResourceKey<EntityType<?>> SPIRITUALIST_KEY = ResourceKey.create(Registries.ENTITY_TYPE, EchoAbyss.id("spiritualist"));
    public static final EntityType<EchoVillager> SPIRITUALIST = EntityType.Builder.of(EchoVillager::new, MobCategory.MISC)
        .sized(0.6F, 1.95F)
        .clientTrackingRange(10)
        .build(SPIRITUALIST_KEY);
    public static final ResourceKey<EntityType<?>> ECHO_KEEPER_KEY = ResourceKey.create(Registries.ENTITY_TYPE, EchoAbyss.id("echo_keeper"));
    public static final EntityType<EchoVillager> ECHO_KEEPER = EntityType.Builder.of(EchoVillager::new, MobCategory.MISC)
        .sized(0.6F, 1.95F)
        .clientTrackingRange(10)
        .build(ECHO_KEEPER_KEY);

    static {
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ECHO_WARDEN_KEY, ECHO_WARDEN);
        Registry.register(BuiltInRegistries.ENTITY_TYPE, BELL_WARDEN_KEY, BELL_WARDEN);
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ECHO_BLAZE_KEY, ECHO_BLAZE);
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ECHO_GOLEM_KEY, ECHO_GOLEM);
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ECHO_DRAGON_KEY, ECHO_DRAGON);
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ECHO_MONK_KEY, ECHO_MONK);
        FabricDefaultAttributeRegistry.register(ECHO_MONK, net.minecraft.world.entity.npc.villager.Villager.createAttributes());
        Registry.register(BuiltInRegistries.ENTITY_TYPE, BELL_PRIEST_KEY, BELL_PRIEST);
        FabricDefaultAttributeRegistry.register(BELL_PRIEST, net.minecraft.world.entity.npc.villager.Villager.createAttributes());
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ECHO_SCHOLAR_KEY, ECHO_SCHOLAR);
        FabricDefaultAttributeRegistry.register(ECHO_SCHOLAR, net.minecraft.world.entity.npc.villager.Villager.createAttributes());
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ECHO_SMITH_KEY, ECHO_SMITH);
        FabricDefaultAttributeRegistry.register(ECHO_SMITH, net.minecraft.world.entity.npc.villager.Villager.createAttributes());
        Registry.register(BuiltInRegistries.ENTITY_TYPE, SPIRITUALIST_KEY, SPIRITUALIST);
        FabricDefaultAttributeRegistry.register(SPIRITUALIST, net.minecraft.world.entity.npc.villager.Villager.createAttributes());
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ECHO_KEEPER_KEY, ECHO_KEEPER);
        FabricDefaultAttributeRegistry.register(ECHO_KEEPER, net.minecraft.world.entity.npc.villager.Villager.createAttributes());
        FabricDefaultAttributeRegistry.register(ECHO_DRAGON, EnderDragon.createAttributes()
            .add(Attributes.MAX_HEALTH, 250.0));
        FabricDefaultAttributeRegistry.register(ECHO_WARDEN, Warden.createAttributes()
            .add(Attributes.MAX_HEALTH, 150.0)
            .add(Attributes.ATTACK_DAMAGE, 18.0));
        FabricDefaultAttributeRegistry.register(BELL_WARDEN, Warden.createAttributes()
            .add(Attributes.MAX_HEALTH, 100.0)
            .add(Attributes.ATTACK_DAMAGE, 14.0));
        FabricDefaultAttributeRegistry.register(ECHO_BLAZE, Blaze.createAttributes()
            .add(Attributes.MAX_HEALTH, 30.0));
        FabricDefaultAttributeRegistry.register(ECHO_GOLEM, IronGolem.createAttributes()
            .add(Attributes.MAX_HEALTH, 80.0)
            .add(Attributes.ATTACK_DAMAGE, 10.0));
    }

    private ModEntities() {
    }

    /** Calling this loads the class, and the static block above registers everything. */
    public static void initialize() {
    }
}
