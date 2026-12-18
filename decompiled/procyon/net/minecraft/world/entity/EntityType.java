// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.resources.DependantName;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import java.util.function.Supplier;
import io.papermc.paper.annotation.DoNotUse;
import net.kyori.adventure.util.TriState;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.HashMap;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.ProblemReporter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.Iterator;
import net.minecraft.server.MinecraftServer;
import net.minecraft.nbt.Tag;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelReader;
import com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.TypedEntityData;
import java.util.function.Consumer;
import net.minecraft.world.level.Level;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilus;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.animal.equine.TraderLlama;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.entity.vehicle.minecart.MinecartSpawner;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.fish.Salmon;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.monster.skeleton.Parched;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.nautilus.Nautilus;
import net.minecraft.world.entity.animal.equine.Mule;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.entity.animal.equine.Donkey;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.camel.CamelHusk;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.skeleton.Bogged;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.vehicle.boat.Raft;
import net.minecraft.world.entity.vehicle.boat.ChestRaft;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import org.slf4j.Logger;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.flag.FeatureElement;

public class EntityType<T extends Entity> implements FeatureElement, EntityTypeTest<Entity, T>
{
    private static final boolean DEBUG_ENTITIES_WITH_INVALID_IDS;
    private static final Logger LOGGER;
    private final Holder.Reference<EntityType<?>> builtInRegistryHolder;
    public static final Codec<EntityType<?>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, EntityType<?>> STREAM_CODEC;
    private static final float MAGIC_HORSE_WIDTH = 1.3964844f;
    private static final int DISPLAY_TRACKING_RANGE = 10;
    public static final EntityType<Boat> ACACIA_BOAT;
    public static final EntityType<ChestBoat> ACACIA_CHEST_BOAT;
    public static final EntityType<Allay> ALLAY;
    public static final EntityType<AreaEffectCloud> AREA_EFFECT_CLOUD;
    public static final EntityType<Armadillo> ARMADILLO;
    public static final EntityType<ArmorStand> ARMOR_STAND;
    public static final EntityType<Arrow> ARROW;
    public static final EntityType<Axolotl> AXOLOTL;
    public static final EntityType<ChestRaft> BAMBOO_CHEST_RAFT;
    public static final EntityType<Raft> BAMBOO_RAFT;
    public static final EntityType<Bat> BAT;
    public static final EntityType<Bee> BEE;
    public static final EntityType<Boat> BIRCH_BOAT;
    public static final EntityType<ChestBoat> BIRCH_CHEST_BOAT;
    public static final EntityType<Blaze> BLAZE;
    public static final EntityType<Display.BlockDisplay> BLOCK_DISPLAY;
    public static final EntityType<Bogged> BOGGED;
    public static final EntityType<Breeze> BREEZE;
    public static final EntityType<BreezeWindCharge> BREEZE_WIND_CHARGE;
    public static final EntityType<Camel> CAMEL;
    public static final EntityType<CamelHusk> CAMEL_HUSK;
    public static final EntityType<Cat> CAT;
    public static final EntityType<CaveSpider> CAVE_SPIDER;
    public static final EntityType<Boat> CHERRY_BOAT;
    public static final EntityType<ChestBoat> CHERRY_CHEST_BOAT;
    public static final EntityType<MinecartChest> CHEST_MINECART;
    public static final EntityType<Chicken> CHICKEN;
    public static final EntityType<Cod> COD;
    public static final EntityType<CopperGolem> COPPER_GOLEM;
    public static final EntityType<MinecartCommandBlock> COMMAND_BLOCK_MINECART;
    public static final EntityType<Cow> COW;
    public static final EntityType<Creaking> CREAKING;
    public static final EntityType<Creeper> CREEPER;
    public static final EntityType<Boat> DARK_OAK_BOAT;
    public static final EntityType<ChestBoat> DARK_OAK_CHEST_BOAT;
    public static final EntityType<Dolphin> DOLPHIN;
    public static final EntityType<Donkey> DONKEY;
    public static final EntityType<DragonFireball> DRAGON_FIREBALL;
    public static final EntityType<Drowned> DROWNED;
    public static final EntityType<ThrownEgg> EGG;
    public static final EntityType<ElderGuardian> ELDER_GUARDIAN;
    public static final EntityType<EnderMan> ENDERMAN;
    public static final EntityType<Endermite> ENDERMITE;
    public static final EntityType<EnderDragon> ENDER_DRAGON;
    public static final EntityType<ThrownEnderpearl> ENDER_PEARL;
    public static final EntityType<EndCrystal> END_CRYSTAL;
    public static final EntityType<Evoker> EVOKER;
    public static final EntityType<EvokerFangs> EVOKER_FANGS;
    public static final EntityType<ThrownExperienceBottle> EXPERIENCE_BOTTLE;
    public static final EntityType<ExperienceOrb> EXPERIENCE_ORB;
    public static final EntityType<EyeOfEnder> EYE_OF_ENDER;
    public static final EntityType<FallingBlockEntity> FALLING_BLOCK;
    public static final EntityType<LargeFireball> FIREBALL;
    public static final EntityType<FireworkRocketEntity> FIREWORK_ROCKET;
    public static final EntityType<Fox> FOX;
    public static final EntityType<Frog> FROG;
    public static final EntityType<MinecartFurnace> FURNACE_MINECART;
    public static final EntityType<Ghast> GHAST;
    public static final EntityType<HappyGhast> HAPPY_GHAST;
    public static final EntityType<Giant> GIANT;
    public static final EntityType<GlowItemFrame> GLOW_ITEM_FRAME;
    public static final EntityType<GlowSquid> GLOW_SQUID;
    public static final EntityType<Goat> GOAT;
    public static final EntityType<Guardian> GUARDIAN;
    public static final EntityType<Hoglin> HOGLIN;
    public static final EntityType<MinecartHopper> HOPPER_MINECART;
    public static final EntityType<Horse> HORSE;
    public static final EntityType<Husk> HUSK;
    public static final EntityType<Illusioner> ILLUSIONER;
    public static final EntityType<Interaction> INTERACTION;
    public static final EntityType<IronGolem> IRON_GOLEM;
    public static final EntityType<ItemEntity> ITEM;
    public static final EntityType<Display.ItemDisplay> ITEM_DISPLAY;
    public static final EntityType<ItemFrame> ITEM_FRAME;
    public static final EntityType<Boat> JUNGLE_BOAT;
    public static final EntityType<ChestBoat> JUNGLE_CHEST_BOAT;
    public static final EntityType<LeashFenceKnotEntity> LEASH_KNOT;
    public static final EntityType<LightningBolt> LIGHTNING_BOLT;
    public static final EntityType<Llama> LLAMA;
    public static final EntityType<LlamaSpit> LLAMA_SPIT;
    public static final EntityType<MagmaCube> MAGMA_CUBE;
    public static final EntityType<Boat> MANGROVE_BOAT;
    public static final EntityType<ChestBoat> MANGROVE_CHEST_BOAT;
    public static final EntityType<Mannequin> MANNEQUIN;
    public static final EntityType<Marker> MARKER;
    public static final EntityType<Minecart> MINECART;
    public static final EntityType<MushroomCow> MOOSHROOM;
    public static final EntityType<Mule> MULE;
    public static final EntityType<Nautilus> NAUTILUS;
    public static final EntityType<Boat> OAK_BOAT;
    public static final EntityType<ChestBoat> OAK_CHEST_BOAT;
    public static final EntityType<Ocelot> OCELOT;
    public static final EntityType<OminousItemSpawner> OMINOUS_ITEM_SPAWNER;
    public static final EntityType<Painting> PAINTING;
    public static final EntityType<Boat> PALE_OAK_BOAT;
    public static final EntityType<ChestBoat> PALE_OAK_CHEST_BOAT;
    public static final EntityType<Panda> PANDA;
    public static final EntityType<Parched> PARCHED;
    public static final EntityType<Parrot> PARROT;
    public static final EntityType<Phantom> PHANTOM;
    public static final EntityType<Pig> PIG;
    public static final EntityType<Piglin> PIGLIN;
    public static final EntityType<PiglinBrute> PIGLIN_BRUTE;
    public static final EntityType<Pillager> PILLAGER;
    public static final EntityType<PolarBear> POLAR_BEAR;
    public static final EntityType<ThrownSplashPotion> SPLASH_POTION;
    public static final EntityType<ThrownLingeringPotion> LINGERING_POTION;
    public static final EntityType<Pufferfish> PUFFERFISH;
    public static final EntityType<Rabbit> RABBIT;
    public static final EntityType<Ravager> RAVAGER;
    public static final EntityType<Salmon> SALMON;
    public static final EntityType<Sheep> SHEEP;
    public static final EntityType<Shulker> SHULKER;
    public static final EntityType<ShulkerBullet> SHULKER_BULLET;
    public static final EntityType<Silverfish> SILVERFISH;
    public static final EntityType<Skeleton> SKELETON;
    public static final EntityType<SkeletonHorse> SKELETON_HORSE;
    public static final EntityType<Slime> SLIME;
    public static final EntityType<SmallFireball> SMALL_FIREBALL;
    public static final EntityType<Sniffer> SNIFFER;
    public static final EntityType<Snowball> SNOWBALL;
    public static final EntityType<SnowGolem> SNOW_GOLEM;
    public static final EntityType<MinecartSpawner> SPAWNER_MINECART;
    public static final EntityType<SpectralArrow> SPECTRAL_ARROW;
    public static final EntityType<Spider> SPIDER;
    public static final EntityType<Boat> SPRUCE_BOAT;
    public static final EntityType<ChestBoat> SPRUCE_CHEST_BOAT;
    public static final EntityType<Squid> SQUID;
    public static final EntityType<Stray> STRAY;
    public static final EntityType<Strider> STRIDER;
    public static final EntityType<Tadpole> TADPOLE;
    public static final EntityType<Display.TextDisplay> TEXT_DISPLAY;
    public static final EntityType<PrimedTnt> TNT;
    public static final EntityType<MinecartTNT> TNT_MINECART;
    public static final EntityType<TraderLlama> TRADER_LLAMA;
    public static final EntityType<ThrownTrident> TRIDENT;
    public static final EntityType<TropicalFish> TROPICAL_FISH;
    public static final EntityType<Turtle> TURTLE;
    public static final EntityType<Vex> VEX;
    public static final EntityType<Villager> VILLAGER;
    public static final EntityType<Vindicator> VINDICATOR;
    public static final EntityType<WanderingTrader> WANDERING_TRADER;
    public static final EntityType<Warden> WARDEN;
    public static final EntityType<WindCharge> WIND_CHARGE;
    public static final EntityType<Witch> WITCH;
    public static final EntityType<WitherBoss> WITHER;
    public static final EntityType<WitherSkeleton> WITHER_SKELETON;
    public static final EntityType<WitherSkull> WITHER_SKULL;
    public static final EntityType<Wolf> WOLF;
    public static final EntityType<Zoglin> ZOGLIN;
    public static final EntityType<Zombie> ZOMBIE;
    public static final EntityType<ZombieHorse> ZOMBIE_HORSE;
    public static final EntityType<ZombieNautilus> ZOMBIE_NAUTILUS;
    public static final EntityType<ZombieVillager> ZOMBIE_VILLAGER;
    public static final EntityType<ZombifiedPiglin> ZOMBIFIED_PIGLIN;
    public static final EntityType<Player> PLAYER;
    public static final EntityType<FishingHook> FISHING_BOBBER;
    private static final Set<EntityType<?>> OP_ONLY_CUSTOM_DATA;
    private final EntityFactory<T> factory;
    private final MobCategory category;
    private final ImmutableSet<Block> immuneTo;
    private final boolean serialize;
    private final boolean summon;
    private final boolean fireImmune;
    private final boolean canSpawnFarFromPlayer;
    private final int clientTrackingRange;
    public int updateInterval;
    public boolean isRedirectableProjectile;
    public boolean canBreatheUnderWater;
    public boolean canBurnInDayLight;
    public boolean hostileToVillagers;
    public float acceptableDistanceFromVillager;
    private final String descriptionId;
    public boolean dabEnabled;
    private Component description;
    private final Optional<ResourceKey<LootTable>> lootTable;
    private final EntityDimensions dimensions;
    public int trackingRange;
    public boolean isProjectileCustomBox;
    public double customProjectileBoxX;
    public double customProjectileBoxY;
    public double customProjectileBoxZ;
    public boolean isHitCustomBox;
    public double customHitBoxX;
    public double customHitBoxY;
    public double customHitBoxZ;
    private final float spawnDimensionsScale;
    private final FeatureFlagSet requiredFeatures;
    public boolean disabledTicking;
    public boolean loadChunks;
    public boolean waterSensitive;
    public boolean disableGoals;
    public boolean disableDefaultEquipmentPopulation;
    private final boolean allowedInPeaceful;
    
    private static <T extends Entity> EntityType<T> register(final ResourceKey<EntityType<?>> key, final Builder<T> builder) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }
    
    private static ResourceKey<EntityType<?>> vanillaEntityId(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<EntityType<?>>>)Registries.ENTITY_TYPE, Identifier.withDefaultNamespace(name));
    }
    
    private static <T extends Entity> EntityType<T> register(final String key, final Builder<T> builder) {
        return register(vanillaEntityId(key), builder);
    }
    
    public static Identifier getKey(final EntityType<?> entityType) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
    }
    
    public static Optional<EntityType<?>> byString(final String key) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.tryParse(key));
    }
    
    public EntityType(final EntityFactory<T> factory, final MobCategory category, final boolean serialize, final boolean summon, final boolean fireImmune, final boolean canSpawnFarFromPlayer, final ImmutableSet<Block> immuneTo, final EntityDimensions dimensions, final float spawnDimensionsScale, final int clientTrackingRange, final int updateInterval, final String descriptionId, final Optional<ResourceKey<LootTable>> lootTable, final FeatureFlagSet requiredFeatures, final boolean allowedInPeaceful) {
        this.builtInRegistryHolder = BuiltInRegistries.ENTITY_TYPE.createIntrusiveHolder(this);
        this.dabEnabled = false;
        this.trackingRange = -1;
        this.isProjectileCustomBox = false;
        this.isHitCustomBox = false;
        this.factory = factory;
        this.category = category;
        this.canSpawnFarFromPlayer = canSpawnFarFromPlayer;
        this.serialize = serialize;
        this.summon = summon;
        this.fireImmune = fireImmune;
        this.immuneTo = immuneTo;
        this.dimensions = dimensions;
        this.spawnDimensionsScale = spawnDimensionsScale;
        this.clientTrackingRange = clientTrackingRange;
        this.updateInterval = updateInterval;
        this.descriptionId = descriptionId;
        this.lootTable = lootTable;
        this.requiredFeatures = requiredFeatures;
        this.allowedInPeaceful = allowedInPeaceful;
    }
    
    public T spawn(final ServerLevel level, final ItemStack spawnedFrom, final LivingEntity owner, final BlockPos pos, final EntitySpawnReason spawnReason, final boolean shouldOffsetY, final boolean shouldOffsetYMore) {
        return this.spawn(level, spawnedFrom, owner, pos, spawnReason, shouldOffsetY, shouldOffsetYMore, (spawnReason == EntitySpawnReason.DISPENSER) ? CreatureSpawnEvent.SpawnReason.DISPENSE_EGG : CreatureSpawnEvent.SpawnReason.SPAWNER_EGG);
    }
    
    public T spawn(final ServerLevel level, final ItemStack spawnedFrom, final LivingEntity owner, final BlockPos pos, final EntitySpawnReason spawnReason, final boolean shouldOffsetY, final boolean shouldOffsetYMore, final CreatureSpawnEvent.SpawnReason createSpawnReason) {
        Consumer<T> consumer;
        if (spawnedFrom != null) {
            consumer = createDefaultStackConfig(level, spawnedFrom, owner);
        }
        else {
            consumer = (entity -> {});
        }
        return this.spawn(level, consumer, pos, spawnReason, shouldOffsetY, shouldOffsetYMore, createSpawnReason);
    }
    
    public static <T extends Entity> Consumer<T> createDefaultStackConfig(final Level level, final ItemStack stack, final LivingEntity owner) {
        return appendDefaultStackConfig(entity -> {}, level, stack, owner);
    }
    
    public static <T extends Entity> Consumer<T> appendDefaultStackConfig(final Consumer<T> consumer, final Level level, final ItemStack stack, final LivingEntity owner) {
        return (Consumer<T>)appendCustomEntityStackConfig((Consumer<Entity>)appendComponentsConfig((Consumer<T>)consumer, stack), level, stack, owner);
    }
    
    public static <T extends Entity> Consumer<T> appendComponentsConfig(final Consumer<T> consumer, final ItemStack stack) {
        return consumer.andThen(entity -> entity.applyComponentsFromItemStack(stack));
    }
    
    public static <T extends Entity> Consumer<T> appendCustomEntityStackConfig(final Consumer<T> consumer, final Level level, final ItemStack stack, final LivingEntity owner) {
        final TypedEntityData<EntityType<?>> typedEntityData = stack.get((DataComponentType<? extends TypedEntityData<EntityType<?>>>)DataComponents.ENTITY_DATA);
        return (typedEntityData != null) ? consumer.andThen(entity -> {
            try {
                updateCustomEntityTag(level, owner, entity, typedEntityData);
            }
            catch (final Throwable t) {
                EntityType.LOGGER.warn("Error loading spawn egg NBT", t);
            }
        }) : consumer;
    }
    
    public T spawn(final ServerLevel level, final BlockPos pos, final EntitySpawnReason spawnReason) {
        return this.spawn(level, pos, spawnReason, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }
    
    public T spawn(final ServerLevel level, final BlockPos pos, final EntitySpawnReason spawnReason, final CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
        return this.spawn(level, null, pos, spawnReason, false, false, creatureSpawnReason);
    }
    
    public T spawn(final ServerLevel level, final Consumer<T> consumer, final BlockPos pos, final EntitySpawnReason spawnReason, final boolean shouldOffsetY, final boolean shouldOffsetYMore) {
        return this.spawn(level, consumer, pos, spawnReason, shouldOffsetY, shouldOffsetYMore, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }
    
    public T spawn(final ServerLevel level, final Consumer<T> consumer, final BlockPos pos, final EntitySpawnReason spawnReason, final boolean shouldOffsetY, final boolean shouldOffsetYMore, final CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
        final PreCreatureSpawnEvent event = new PreCreatureSpawnEvent(CraftLocation.toBukkit(pos, level), CraftEntityType.minecraftToBukkit(this), creatureSpawnReason);
        if (!event.callEvent()) {
            return null;
        }
        final T entity = this.create(level, consumer, pos, spawnReason, shouldOffsetY, shouldOffsetYMore);
        if (entity != null) {
            level.addFreshEntityWithPassengers(entity, creatureSpawnReason);
            if (entity.isRemoved()) {
                return null;
            }
            if (entity instanceof final Mob mob) {
                mob.playAmbientSound();
            }
        }
        return entity;
    }
    
    public T create(final ServerLevel level, final Consumer<T> consumer, final BlockPos pos, final EntitySpawnReason reason, final boolean shouldOffsetY, final boolean shouldOffsetYMore) {
        final T entity = this.create(level, reason);
        if (entity == null) {
            return null;
        }
        double yOffset;
        if (shouldOffsetY) {
            entity.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
            yOffset = getYOffset(level, pos, shouldOffsetYMore, entity.getBoundingBox());
        }
        else {
            yOffset = 0.0;
        }
        entity.snapTo(pos.getX() + 0.5, pos.getY() + yOffset, pos.getZ() + 0.5, Mth.wrapDegrees(level.random.nextFloat() * 360.0f), 0.0f);
        if (entity instanceof final Mob mob) {
            mob.yHeadRot = mob.getYRot();
            mob.yBodyRot = mob.getYRot();
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), reason, null);
        }
        if (consumer != null) {
            consumer.accept(entity);
        }
        return entity;
    }
    
    protected static double getYOffset(final LevelReader level, final BlockPos pos, final boolean shouldOffsetYMore, final AABB box) {
        AABB aabb = new AABB(pos);
        if (shouldOffsetYMore) {
            aabb = aabb.expandTowards(0.0, -1.0, 0.0);
        }
        final Iterable<VoxelShape> collisions = level.getCollisions(null, aabb);
        return 1.0 + Shapes.collide(Direction.Axis.Y, box, collisions, shouldOffsetYMore ? -2.0 : -1.0);
    }
    
    public static void updateCustomEntityTag(final Level level, final LivingEntity owner, final Entity entity, final TypedEntityData<EntityType<?>> entityData) {
        final MinecraftServer server = level.getServer();
        if (server != null && entity != null && entity.getType() == entityData.type()) {
            if (!level.isClientSide() && entity.getType().onlyOpCanSetNbt()) {
                if (!(owner instanceof Player)) {
                    return;
                }
                final Player player = (Player)owner;
                if (!server.getPlayerList().isOp(player.nameAndId())) {
                    return;
                }
            }
            if (owner == null || !owner.getBukkitEntity().hasPermission("minecraft.nbt.place")) {
                for (final NbtPathArgument.NbtPath tag : level.paperConfig().entities.spawning.filteredEntityTagNbtPaths) {
                    tag.remove(entityData.getUnsafe());
                }
            }
            entityData.loadInto(entity);
        }
    }
    
    public boolean canSerialize() {
        return this.serialize;
    }
    
    public boolean canSummon() {
        return this.summon;
    }
    
    public boolean fireImmune() {
        return this.fireImmune;
    }
    
    public boolean canSpawnFarFromPlayer() {
        return this.canSpawnFarFromPlayer;
    }
    
    public MobCategory getCategory() {
        return this.category;
    }
    
    public String getDescriptionId() {
        return this.descriptionId;
    }
    
    public Component getDescription() {
        if (this.description == null) {
            this.description = Component.translatable(this.getDescriptionId());
        }
        return this.description;
    }
    
    @Override
    public String toString() {
        return this.getDescriptionId();
    }
    
    public String toShortString() {
        final int index = this.getDescriptionId().lastIndexOf(46);
        return (index == -1) ? this.getDescriptionId() : this.getDescriptionId().substring(index + 1);
    }
    
    public Optional<ResourceKey<LootTable>> getDefaultLootTable() {
        return this.lootTable;
    }
    
    public float getWidth() {
        return this.dimensions.width();
    }
    
    public float getHeight() {
        return this.dimensions.height();
    }
    
    @Override
    public FeatureFlagSet requiredFeatures() {
        return this.requiredFeatures;
    }
    
    public T create(final Level level, final EntitySpawnReason spawnReason) {
        return (T)(this.isEnabled(level.enabledFeatures()) ? this.factory.create(this, level) : null);
    }
    
    public static Optional<Entity> create(final ValueInput input, final Level level, final EntitySpawnReason spawnReason) {
        return create(input, level, spawnReason, false);
    }
    
    public static Optional<Entity> create(final ValueInput input, final Level level, final EntitySpawnReason spawnReason, final boolean generation) {
        return Util.ifElse(by(input).map(entityType -> entityType.create(level, spawnReason)), entity -> {
            if (generation) {
                entity.generation = true;
            }
            entity.load(input);
        }, () -> {
            EntityType.LOGGER.warn("Skipping Entity with id {}", input.getStringOr("id", "[invalid]"));
            if ((EntityType.DEBUG_ENTITIES_WITH_INVALID_IDS || level.getCraftServer().getServer().isDebugging()) && input instanceof TagValueInput) {
                final TagValueInput tagInput = (TagValueInput)input;
                EntityType.LOGGER.warn("Skipped entity tag: {}", tagInput.input);
            }
        });
    }
    
    public static Optional<Entity> create(final EntityType<?> entityType, final ValueInput input, final Level level, final EntitySpawnReason spawnReason) {
        final Optional<Entity> optional = Optional.ofNullable(entityType.create(level, spawnReason));
        optional.ifPresent(entity -> entity.load(input));
        return optional;
    }
    
    public AABB getSpawnAABB(final double x, final double y, final double z) {
        final float f = this.spawnDimensionsScale * this.getWidth() / 2.0f;
        final float f2 = this.spawnDimensionsScale * this.getHeight();
        return new AABB(x - f, y, z - f, x + f, y + f2, z + f);
    }
    
    public boolean isBlockDangerous(final BlockState state) {
        return !this.immuneTo.contains(state.getBlock()) && ((!this.fireImmune && NodeEvaluator.isBurningBlock(state)) || state.is(Blocks.WITHER_ROSE) || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.CACTUS) || state.is(Blocks.POWDER_SNOW));
    }
    
    public EntityDimensions getDimensions() {
        return this.dimensions;
    }
    
    public static Optional<EntityType<?>> by(final ValueInput input) {
        return input.read("id", EntityType.CODEC);
    }
    
    public static Entity loadEntityRecursive(final CompoundTag entityTag, final Level level, final EntitySpawnReason spawnReason, final EntityProcessor processor) {
        Entity var5;
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(EntityType.LOGGER)) {
            var5 = loadEntityRecursive(TagValueInput.create(scopedCollector, level.registryAccess(), entityTag), level, spawnReason, processor);
        }
        return var5;
    }
    
    public static Entity loadEntityRecursive(final EntityType<?> entityType, final CompoundTag tag, final Level level, final EntitySpawnReason spawnReason, final EntityProcessor processor) {
        Entity var6;
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(EntityType.LOGGER)) {
            var6 = loadEntityRecursive(entityType, TagValueInput.create(scopedCollector, level.registryAccess(), tag), level, spawnReason, processor);
        }
        return var6;
    }
    
    public static Entity loadEntityRecursive(final ValueInput input, final Level level, final EntitySpawnReason spawnReason, final EntityProcessor processor) {
        final Optional<Entity> loadStaticEntity = loadStaticEntity(input, level, spawnReason);
        Objects.requireNonNull(processor);
        return loadStaticEntity.map((Function<? super Entity, ?>)processor::process).map(entity -> loadPassengersRecursive(entity, input, level, spawnReason, processor)).orElse(null);
    }
    
    public static Entity loadEntityRecursive(final EntityType<?> entityType, final ValueInput input, final Level level, final EntitySpawnReason spawnReason, final EntityProcessor processor) {
        final Optional<Entity> loadStaticEntity = loadStaticEntity(entityType, input, level, spawnReason);
        Objects.requireNonNull(processor);
        return loadStaticEntity.map((Function<? super Entity, ?>)processor::process).map(entity -> loadPassengersRecursive(entity, input, level, spawnReason, processor)).orElse(null);
    }
    
    private static Entity loadPassengersRecursive(final Entity entity, final ValueInput input, final Level level, final EntitySpawnReason spawnReason, final EntityProcessor processor) {
        for (final ValueInput valueInput : input.childrenListOrEmpty("Passengers")) {
            final Entity entity2 = loadEntityRecursive(valueInput, level, spawnReason, processor);
            if (entity2 != null) {
                entity2.startRiding(entity, true, false);
            }
        }
        return entity;
    }
    
    public static Stream<Entity> loadEntitiesRecursive(final ValueInput.ValueInputList input, final Level level, final EntitySpawnReason spawnReason) {
        final Map<EntityType<?>, Integer> loadedEntityCounts = new HashMap<EntityType<?>, Integer>();
        return input.stream().mapMulti((valueInput, consumer) -> loadEntityRecursive(valueInput, level, spawnReason, entity -> {
            final EntityType<?> entityType = entity.getType();
            final int saveLimit = level.paperConfig().chunks.entityPerChunkSaveLimit.getOrDefault(entityType, -1);
            if (saveLimit > -1) {
                if (loadedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                    return null;
                }
                else {
                    loadedEntityCounts.merge(entityType, 1, Integer::sum);
                }
            }
            consumer.accept(entity);
            return entity;
        }));
    }
    
    private static Optional<Entity> loadStaticEntity(final ValueInput input, final Level level, final EntitySpawnReason spawnReason) {
        try {
            return create(input, level, spawnReason);
        }
        catch (final RuntimeException var4) {
            EntityType.LOGGER.warn("Exception loading entity: ", var4);
            return Optional.empty();
        }
    }
    
    private static Optional<Entity> loadStaticEntity(final EntityType<?> entityType, final ValueInput input, final Level level, final EntitySpawnReason spawnReason) {
        try {
            return create(entityType, input, level, spawnReason);
        }
        catch (final RuntimeException var5) {
            EntityType.LOGGER.warn("Exception loading entity: ", var5);
            return Optional.empty();
        }
    }
    
    public int clientTrackingRange() {
        return this.clientTrackingRange;
    }
    
    public int updateInterval() {
        return this.updateInterval;
    }
    
    public boolean trackDeltas() {
        return this != EntityType.PLAYER && this != EntityType.LLAMA_SPIT && this != EntityType.WITHER && this != EntityType.BAT && this != EntityType.ITEM_FRAME && this != EntityType.GLOW_ITEM_FRAME && this != EntityType.LEASH_KNOT && this != EntityType.PAINTING && this != EntityType.END_CRYSTAL && this != EntityType.EVOKER_FANGS;
    }
    
    public boolean is(final TagKey<EntityType<?>> tag) {
        return this.builtInRegistryHolder.is(tag);
    }
    
    public boolean is(final HolderSet<EntityType<?>> entityType) {
        return entityType.contains(this.builtInRegistryHolder);
    }
    
    @Override
    public T tryCast(final Entity entity) {
        return (T)((entity.getType() == this) ? entity : null);
    }
    
    @Override
    public Class<? extends Entity> getBaseClass() {
        return Entity.class;
    }
    
    @Deprecated
    public Holder.Reference<EntityType<?>> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }
    
    public final boolean isTypeAllowedInPeaceful() {
        return this.allowedInPeaceful;
    }
    
    public final boolean isAllowedInPeaceful(final CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            return this.isTypeAllowedInPeaceful();
        }
        final ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, MinecraftServer.getServer().registryAccess(), tag);
        final TriState override = Mob.readDespawnInPeacefulOverride(input);
        return !override.toBooleanOrElse(!this.isTypeAllowedInPeaceful());
    }
    
    @DoNotUse
    public final boolean isAllowedInPeaceful() {
        return this.isTypeAllowedInPeaceful();
    }
    
    private static EntityFactory<Boat> boatFactory(final Supplier<Item> boatItemGetter) {
        return (entityType, level) -> new Boat(entityType, level, boatItemGetter);
    }
    
    private static EntityFactory<ChestBoat> chestBoatFactory(final Supplier<Item> boatItemGetter) {
        return (entityType, level) -> new ChestBoat(entityType, level, boatItemGetter);
    }
    
    private static EntityFactory<Raft> raftFactory(final Supplier<Item> raftItemGetter) {
        return (entityType, level) -> new Raft(entityType, level, raftItemGetter);
    }
    
    private static EntityFactory<ChestRaft> chestRaftFactory(final Supplier<Item> raftItemGetter) {
        return (entityType, level) -> new ChestRaft(entityType, level, raftItemGetter);
    }
    
    public boolean onlyOpCanSetNbt() {
        return EntityType.OP_ONLY_CUSTOM_DATA.contains(this);
    }
    
    static {
        DEBUG_ENTITIES_WITH_INVALID_IDS = Boolean.getBoolean("paper.debugEntitiesWithInvalidIds");
        LOGGER = LogUtils.getLogger();
        CODEC = BuiltInRegistries.ENTITY_TYPE.byNameCodec();
        STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<EntityType<?>>>)Registries.ENTITY_TYPE);
        ACACIA_BOAT = register("acacia_boat", Builder.of(boatFactory(() -> Items.ACACIA_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        ACACIA_CHEST_BOAT = register("acacia_chest_boat", Builder.of(chestBoatFactory(() -> Items.ACACIA_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        ALLAY = register("allay", Builder.of(Allay::new, MobCategory.CREATURE).sized(0.35f, 0.6f).eyeHeight(0.36f).ridingOffset(0.04f).clientTrackingRange(8).updateInterval(2));
        AREA_EFFECT_CLOUD = register("area_effect_cloud", Builder.of(AreaEffectCloud::new, MobCategory.MISC).noLootTable().fireImmune().sized(6.0f, 0.5f).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE));
        ARMADILLO = register("armadillo", Builder.of(Armadillo::new, MobCategory.CREATURE).sized(0.7f, 0.65f).eyeHeight(0.26f).clientTrackingRange(10));
        ARMOR_STAND = register("armor_stand", Builder.of(ArmorStand::new, MobCategory.MISC).sized(0.5f, 1.975f).eyeHeight(1.7775f).clientTrackingRange(10));
        ARROW = register("arrow", Builder.of(Arrow::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f).eyeHeight(0.13f).clientTrackingRange(4).updateInterval(20));
        AXOLOTL = register("axolotl", Builder.of(Axolotl::new, MobCategory.AXOLOTLS).sized(0.75f, 0.42f).eyeHeight(0.2751f).clientTrackingRange(10));
        BAMBOO_CHEST_RAFT = register("bamboo_chest_raft", Builder.of(chestRaftFactory(() -> Items.BAMBOO_CHEST_RAFT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        BAMBOO_RAFT = register("bamboo_raft", Builder.of(raftFactory(() -> Items.BAMBOO_RAFT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        BAT = register("bat", Builder.of(Bat::new, MobCategory.AMBIENT).sized(0.5f, 0.9f).eyeHeight(0.45f).clientTrackingRange(5));
        BEE = register("bee", Builder.of(Bee::new, MobCategory.CREATURE).sized(0.7f, 0.6f).eyeHeight(0.3f).clientTrackingRange(8));
        BIRCH_BOAT = register("birch_boat", Builder.of(boatFactory(() -> Items.BIRCH_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        BIRCH_CHEST_BOAT = register("birch_chest_boat", Builder.of(chestBoatFactory(() -> Items.BIRCH_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        BLAZE = register("blaze", Builder.of(Blaze::new, MobCategory.MONSTER).fireImmune().sized(0.6f, 1.8f).clientTrackingRange(8).notInPeaceful());
        BLOCK_DISPLAY = register("block_display", Builder.of(Display.BlockDisplay::new, MobCategory.MISC).noLootTable().sized(0.0f, 0.0f).clientTrackingRange(10).updateInterval(1));
        BOGGED = register("bogged", Builder.of(Bogged::new, MobCategory.MONSTER).sized(0.6f, 1.99f).eyeHeight(1.74f).ridingOffset(-0.7f).clientTrackingRange(8).notInPeaceful());
        BREEZE = register("breeze", Builder.of(Breeze::new, MobCategory.MONSTER).sized(0.6f, 1.77f).eyeHeight(1.3452f).clientTrackingRange(10).notInPeaceful());
        BREEZE_WIND_CHARGE = register("breeze_wind_charge", Builder.of(BreezeWindCharge::new, MobCategory.MISC).noLootTable().sized(0.3125f, 0.3125f).eyeHeight(0.0f).clientTrackingRange(4).updateInterval(10));
        CAMEL = register("camel", Builder.of(Camel::new, MobCategory.CREATURE).sized(1.7f, 2.375f).eyeHeight(2.275f).clientTrackingRange(10));
        CAMEL_HUSK = register("camel_husk", Builder.of(CamelHusk::new, MobCategory.MONSTER).sized(1.7f, 2.375f).eyeHeight(2.275f).clientTrackingRange(10));
        CAT = register("cat", Builder.of(Cat::new, MobCategory.CREATURE).sized(0.6f, 0.7f).eyeHeight(0.35f).passengerAttachments(0.5125f).clientTrackingRange(8));
        CAVE_SPIDER = register("cave_spider", Builder.of(CaveSpider::new, MobCategory.MONSTER).sized(0.7f, 0.5f).eyeHeight(0.45f).clientTrackingRange(8).notInPeaceful());
        CHERRY_BOAT = register("cherry_boat", Builder.of(boatFactory(() -> Items.CHERRY_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        CHERRY_CHEST_BOAT = register("cherry_chest_boat", Builder.of(chestBoatFactory(() -> Items.CHERRY_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        CHEST_MINECART = register("chest_minecart", Builder.of(MinecartChest::new, MobCategory.MISC).noLootTable().sized(0.98f, 0.7f).passengerAttachments(0.1875f).clientTrackingRange(8));
        CHICKEN = register("chicken", Builder.of(Chicken::new, MobCategory.CREATURE).sized(0.4f, 0.7f).eyeHeight(0.644f).passengerAttachments(new Vec3(0.0, 0.7, -0.1)).clientTrackingRange(10));
        COD = register("cod", Builder.of(Cod::new, MobCategory.WATER_AMBIENT).sized(0.5f, 0.3f).eyeHeight(0.195f).clientTrackingRange(4));
        COPPER_GOLEM = register("copper_golem", Builder.of(CopperGolem::new, MobCategory.MISC).sized(0.49f, 0.98f).eyeHeight(0.8125f).clientTrackingRange(10));
        COMMAND_BLOCK_MINECART = register("command_block_minecart", Builder.of(MinecartCommandBlock::new, MobCategory.MISC).noLootTable().sized(0.98f, 0.7f).passengerAttachments(0.1875f).clientTrackingRange(8));
        COW = register("cow", Builder.of(Cow::new, MobCategory.CREATURE).sized(0.9f, 1.4f).eyeHeight(1.3f).passengerAttachments(1.36875f).clientTrackingRange(10));
        CREAKING = register("creaking", Builder.of(Creaking::new, MobCategory.MONSTER).sized(0.9f, 2.7f).eyeHeight(2.3f).clientTrackingRange(8).notInPeaceful());
        CREEPER = register("creeper", Builder.of(Creeper::new, MobCategory.MONSTER).sized(0.6f, 1.7f).clientTrackingRange(8).notInPeaceful());
        DARK_OAK_BOAT = register("dark_oak_boat", Builder.of(boatFactory(() -> Items.DARK_OAK_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        DARK_OAK_CHEST_BOAT = register("dark_oak_chest_boat", Builder.of(chestBoatFactory(() -> Items.DARK_OAK_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        DOLPHIN = register("dolphin", Builder.of(Dolphin::new, MobCategory.WATER_CREATURE).sized(0.9f, 0.6f).eyeHeight(0.3f));
        DONKEY = register("donkey", Builder.of(Donkey::new, MobCategory.CREATURE).sized(1.3964844f, 1.5f).eyeHeight(1.425f).passengerAttachments(1.1125f).clientTrackingRange(10));
        DRAGON_FIREBALL = register("dragon_fireball", Builder.of(DragonFireball::new, MobCategory.MISC).noLootTable().sized(1.0f, 1.0f).clientTrackingRange(4).updateInterval(10));
        DROWNED = register("drowned", Builder.of(Drowned::new, MobCategory.MONSTER).sized(0.6f, 1.95f).eyeHeight(1.74f).passengerAttachments(2.0125f).ridingOffset(-0.7f).clientTrackingRange(8).notInPeaceful());
        EGG = register("egg", Builder.of(ThrownEgg::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));
        ELDER_GUARDIAN = register("elder_guardian", Builder.of(ElderGuardian::new, MobCategory.MONSTER).sized(1.9975f, 1.9975f).eyeHeight(0.99875f).passengerAttachments(2.350625f).clientTrackingRange(10).notInPeaceful());
        ENDERMAN = register("enderman", Builder.of(EnderMan::new, MobCategory.MONSTER).sized(0.6f, 2.9f).eyeHeight(2.55f).passengerAttachments(2.80625f).clientTrackingRange(8).notInPeaceful());
        ENDERMITE = register("endermite", Builder.of(Endermite::new, MobCategory.MONSTER).sized(0.4f, 0.3f).eyeHeight(0.13f).passengerAttachments(0.2375f).clientTrackingRange(8).notInPeaceful());
        ENDER_DRAGON = register("ender_dragon", Builder.of(EnderDragon::new, MobCategory.MONSTER).fireImmune().sized(16.0f, 8.0f).passengerAttachments(3.0f).clientTrackingRange(10));
        ENDER_PEARL = register("ender_pearl", Builder.of(ThrownEnderpearl::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));
        END_CRYSTAL = register("end_crystal", Builder.of(EndCrystal::new, MobCategory.MISC).noLootTable().fireImmune().sized(2.0f, 2.0f).clientTrackingRange(16).updateInterval(Integer.MAX_VALUE));
        EVOKER = register("evoker", Builder.of(Evoker::new, MobCategory.MONSTER).sized(0.6f, 1.95f).passengerAttachments(2.0f).ridingOffset(-0.6f).clientTrackingRange(8).notInPeaceful());
        EVOKER_FANGS = register("evoker_fangs", Builder.of(EvokerFangs::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.8f).clientTrackingRange(6).updateInterval(2));
        EXPERIENCE_BOTTLE = register("experience_bottle", Builder.of(ThrownExperienceBottle::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));
        EXPERIENCE_ORB = register("experience_orb", Builder.of(ExperienceOrb::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f).clientTrackingRange(6).updateInterval(20));
        EYE_OF_ENDER = register("eye_of_ender", Builder.of(EyeOfEnder::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(4));
        FALLING_BLOCK = register("falling_block", Builder.of(FallingBlockEntity::new, MobCategory.MISC).noLootTable().sized(0.98f, 0.98f).clientTrackingRange(10).updateInterval(20));
        FIREBALL = register("fireball", Builder.of(LargeFireball::new, MobCategory.MISC).noLootTable().sized(1.0f, 1.0f).clientTrackingRange(4).updateInterval(10));
        FIREWORK_ROCKET = register("firework_rocket", Builder.of(FireworkRocketEntity::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));
        FOX = register("fox", Builder.of(Fox::new, MobCategory.CREATURE).sized(0.6f, 0.7f).eyeHeight(0.4f).passengerAttachments(new Vec3(0.0, 0.6375, -0.25)).clientTrackingRange(8).immuneTo(Blocks.SWEET_BERRY_BUSH));
        FROG = register("frog", Builder.of(Frog::new, MobCategory.CREATURE).sized(0.5f, 0.5f).passengerAttachments(new Vec3(0.0, 0.375, -0.25)).clientTrackingRange(10));
        FURNACE_MINECART = register("furnace_minecart", Builder.of(MinecartFurnace::new, MobCategory.MISC).noLootTable().sized(0.98f, 0.7f).passengerAttachments(0.1875f).clientTrackingRange(8));
        GHAST = register("ghast", Builder.of(Ghast::new, MobCategory.MONSTER).fireImmune().sized(4.0f, 4.0f).eyeHeight(2.6f).passengerAttachments(4.0625f).ridingOffset(0.5f).clientTrackingRange(10).notInPeaceful());
        HAPPY_GHAST = register("happy_ghast", Builder.of(HappyGhast::new, MobCategory.CREATURE).sized(4.0f, 4.0f).eyeHeight(2.6f).passengerAttachments(new Vec3(0.0, 4.0, 1.7), new Vec3(-1.7, 4.0, 0.0), new Vec3(0.0, 4.0, -1.7), new Vec3(1.7, 4.0, 0.0)).ridingOffset(0.5f).clientTrackingRange(10));
        GIANT = register("giant", Builder.of(Giant::new, MobCategory.MONSTER).sized(3.6f, 12.0f).eyeHeight(10.44f).ridingOffset(-3.75f).clientTrackingRange(10).notInPeaceful());
        GLOW_ITEM_FRAME = register("glow_item_frame", Builder.of(GlowItemFrame::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f).eyeHeight(0.0f).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE));
        GLOW_SQUID = register("glow_squid", Builder.of(GlowSquid::new, MobCategory.UNDERGROUND_WATER_CREATURE).sized(0.8f, 0.8f).eyeHeight(0.4f).clientTrackingRange(10));
        GOAT = register("goat", Builder.of(Goat::new, MobCategory.CREATURE).sized(0.9f, 1.3f).passengerAttachments(1.1125f).clientTrackingRange(10));
        GUARDIAN = register("guardian", Builder.of(Guardian::new, MobCategory.MONSTER).sized(0.85f, 0.85f).eyeHeight(0.425f).passengerAttachments(0.975f).clientTrackingRange(8).notInPeaceful());
        HOGLIN = register("hoglin", Builder.of(Hoglin::new, MobCategory.MONSTER).sized(1.3964844f, 1.4f).passengerAttachments(1.49375f).clientTrackingRange(8));
        HOPPER_MINECART = register("hopper_minecart", Builder.of(MinecartHopper::new, MobCategory.MISC).noLootTable().sized(0.98f, 0.7f).passengerAttachments(0.1875f).clientTrackingRange(8));
        HORSE = register("horse", Builder.of(Horse::new, MobCategory.CREATURE).sized(1.3964844f, 1.6f).eyeHeight(1.52f).passengerAttachments(1.44375f).clientTrackingRange(10));
        HUSK = register("husk", Builder.of(Husk::new, MobCategory.MONSTER).sized(0.6f, 1.95f).eyeHeight(1.74f).passengerAttachments(2.075f).ridingOffset(-0.7f).clientTrackingRange(8).notInPeaceful());
        ILLUSIONER = register("illusioner", Builder.of(Illusioner::new, MobCategory.MONSTER).sized(0.6f, 1.95f).passengerAttachments(2.0f).ridingOffset(-0.6f).clientTrackingRange(8).notInPeaceful());
        INTERACTION = register("interaction", Builder.of(Interaction::new, MobCategory.MISC).noLootTable().sized(0.0f, 0.0f).clientTrackingRange(10));
        IRON_GOLEM = register("iron_golem", Builder.of(IronGolem::new, MobCategory.MISC).sized(1.4f, 2.7f).clientTrackingRange(10));
        ITEM = register("item", Builder.of(ItemEntity::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).eyeHeight(0.2125f).clientTrackingRange(6).updateInterval(20));
        ITEM_DISPLAY = register("item_display", Builder.of(Display.ItemDisplay::new, MobCategory.MISC).noLootTable().sized(0.0f, 0.0f).clientTrackingRange(10).updateInterval(1));
        ITEM_FRAME = register("item_frame", Builder.of(ItemFrame::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f).eyeHeight(0.0f).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE));
        JUNGLE_BOAT = register("jungle_boat", Builder.of(boatFactory(() -> Items.JUNGLE_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        JUNGLE_CHEST_BOAT = register("jungle_chest_boat", Builder.of(chestBoatFactory(() -> Items.JUNGLE_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        LEASH_KNOT = register("leash_knot", Builder.of(LeashFenceKnotEntity::new, MobCategory.MISC).noLootTable().noSave().sized(0.375f, 0.5f).eyeHeight(0.0625f).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE));
        LIGHTNING_BOLT = register("lightning_bolt", Builder.of(LightningBolt::new, MobCategory.MISC).noLootTable().noSave().sized(0.0f, 0.0f).clientTrackingRange(16).updateInterval(Integer.MAX_VALUE));
        LLAMA = register("llama", Builder.of(Llama::new, MobCategory.CREATURE).sized(0.9f, 1.87f).eyeHeight(1.7765f).passengerAttachments(new Vec3(0.0, 1.37, -0.3)).clientTrackingRange(10));
        LLAMA_SPIT = register("llama_spit", Builder.of(LlamaSpit::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));
        MAGMA_CUBE = register("magma_cube", Builder.of(MagmaCube::new, MobCategory.MONSTER).fireImmune().sized(0.52f, 0.52f).eyeHeight(0.325f).spawnDimensionsScale(4.0f).clientTrackingRange(8).notInPeaceful());
        MANGROVE_BOAT = register("mangrove_boat", Builder.of(boatFactory(() -> Items.MANGROVE_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        MANGROVE_CHEST_BOAT = register("mangrove_chest_boat", Builder.of(chestBoatFactory(() -> Items.MANGROVE_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        MANNEQUIN = register("mannequin", Builder.of(Mannequin::create, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).vehicleAttachment(Avatar.DEFAULT_VEHICLE_ATTACHMENT).clientTrackingRange(32).updateInterval(2));
        MARKER = register("marker", Builder.of(Marker::new, MobCategory.MISC).noLootTable().sized(0.0f, 0.0f).clientTrackingRange(0));
        MINECART = register("minecart", Builder.of(Minecart::new, MobCategory.MISC).noLootTable().sized(0.98f, 0.7f).passengerAttachments(0.1875f).clientTrackingRange(8));
        MOOSHROOM = register("mooshroom", Builder.of(MushroomCow::new, MobCategory.CREATURE).sized(0.9f, 1.4f).eyeHeight(1.3f).passengerAttachments(1.36875f).clientTrackingRange(10));
        MULE = register("mule", Builder.of(Mule::new, MobCategory.CREATURE).sized(1.3964844f, 1.6f).eyeHeight(1.52f).passengerAttachments(1.2125f).clientTrackingRange(8));
        NAUTILUS = register("nautilus", Builder.of(Nautilus::new, MobCategory.WATER_CREATURE).sized(0.875f, 0.95f).passengerAttachments(1.1375f).eyeHeight(0.2751f).clientTrackingRange(10));
        OAK_BOAT = register("oak_boat", Builder.of(boatFactory(() -> Items.OAK_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        OAK_CHEST_BOAT = register("oak_chest_boat", Builder.of(chestBoatFactory(() -> Items.OAK_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        OCELOT = register("ocelot", Builder.of(Ocelot::new, MobCategory.CREATURE).sized(0.6f, 0.7f).passengerAttachments(0.6375f).clientTrackingRange(10));
        OMINOUS_ITEM_SPAWNER = register("ominous_item_spawner", Builder.of(OminousItemSpawner::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).clientTrackingRange(8));
        PAINTING = register("painting", Builder.of(Painting::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE));
        PALE_OAK_BOAT = register("pale_oak_boat", Builder.of(boatFactory(() -> Items.PALE_OAK_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        PALE_OAK_CHEST_BOAT = register("pale_oak_chest_boat", Builder.of(chestBoatFactory(() -> Items.PALE_OAK_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        PANDA = register("panda", Builder.of(Panda::new, MobCategory.CREATURE).sized(1.3f, 1.25f).clientTrackingRange(10));
        PARCHED = register("parched", Builder.of(Parched::new, MobCategory.MONSTER).sized(0.6f, 1.99f).eyeHeight(1.74f).ridingOffset(-0.7f).clientTrackingRange(8).notInPeaceful());
        PARROT = register("parrot", Builder.of(Parrot::new, MobCategory.CREATURE).sized(0.5f, 0.9f).eyeHeight(0.54f).passengerAttachments(0.4625f).clientTrackingRange(8));
        PHANTOM = register("phantom", Builder.of(Phantom::new, MobCategory.MONSTER).sized(0.9f, 0.5f).eyeHeight(0.175f).passengerAttachments(0.3375f).ridingOffset(-0.125f).clientTrackingRange(8).notInPeaceful());
        PIG = register("pig", Builder.of(Pig::new, MobCategory.CREATURE).sized(0.9f, 0.9f).passengerAttachments(0.86875f).clientTrackingRange(10));
        PIGLIN = register("piglin", Builder.of(Piglin::new, MobCategory.MONSTER).sized(0.6f, 1.95f).eyeHeight(1.79f).passengerAttachments(2.0125f).ridingOffset(-0.7f).clientTrackingRange(8));
        PIGLIN_BRUTE = register("piglin_brute", Builder.of(PiglinBrute::new, MobCategory.MONSTER).sized(0.6f, 1.95f).eyeHeight(1.79f).passengerAttachments(2.0125f).ridingOffset(-0.7f).clientTrackingRange(8).notInPeaceful());
        PILLAGER = register("pillager", Builder.of(Pillager::new, MobCategory.MONSTER).canSpawnFarFromPlayer().sized(0.6f, 1.95f).passengerAttachments(2.0f).ridingOffset(-0.6f).clientTrackingRange(8).notInPeaceful());
        POLAR_BEAR = register("polar_bear", Builder.of(PolarBear::new, MobCategory.CREATURE).immuneTo(Blocks.POWDER_SNOW).sized(1.4f, 1.4f).clientTrackingRange(10));
        SPLASH_POTION = register("splash_potion", Builder.of(ThrownSplashPotion::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));
        LINGERING_POTION = register("lingering_potion", Builder.of(ThrownLingeringPotion::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));
        PUFFERFISH = register("pufferfish", Builder.of(Pufferfish::new, MobCategory.WATER_AMBIENT).sized(0.7f, 0.7f).eyeHeight(0.455f).clientTrackingRange(4));
        RABBIT = register("rabbit", Builder.of(Rabbit::new, MobCategory.CREATURE).sized(0.4f, 0.5f).clientTrackingRange(8));
        RAVAGER = register("ravager", Builder.of(Ravager::new, MobCategory.MONSTER).sized(1.95f, 2.2f).passengerAttachments(new Vec3(0.0, 2.2625, -0.0625)).clientTrackingRange(10).notInPeaceful());
        SALMON = register("salmon", Builder.of(Salmon::new, MobCategory.WATER_AMBIENT).sized(0.7f, 0.4f).eyeHeight(0.26f).clientTrackingRange(4));
        SHEEP = register("sheep", Builder.of(Sheep::new, MobCategory.CREATURE).sized(0.9f, 1.3f).eyeHeight(1.235f).passengerAttachments(1.2375f).clientTrackingRange(10));
        SHULKER = register("shulker", Builder.of(Shulker::new, MobCategory.MONSTER).fireImmune().canSpawnFarFromPlayer().sized(1.0f, 1.0f).eyeHeight(0.5f).clientTrackingRange(10));
        SHULKER_BULLET = register("shulker_bullet", Builder.of(ShulkerBullet::new, MobCategory.MISC).noLootTable().sized(0.3125f, 0.3125f).clientTrackingRange(8));
        SILVERFISH = register("silverfish", Builder.of(Silverfish::new, MobCategory.MONSTER).sized(0.4f, 0.3f).eyeHeight(0.13f).passengerAttachments(0.2375f).clientTrackingRange(8).notInPeaceful());
        SKELETON = register("skeleton", Builder.of(Skeleton::new, MobCategory.MONSTER).sized(0.6f, 1.99f).eyeHeight(1.74f).ridingOffset(-0.7f).clientTrackingRange(8).notInPeaceful());
        SKELETON_HORSE = register("skeleton_horse", Builder.of(SkeletonHorse::new, MobCategory.CREATURE).sized(1.3964844f, 1.6f).eyeHeight(1.52f).passengerAttachments(1.31875f).clientTrackingRange(10));
        SLIME = register("slime", Builder.of(Slime::new, MobCategory.MONSTER).sized(0.52f, 0.52f).eyeHeight(0.325f).spawnDimensionsScale(4.0f).clientTrackingRange(10).notInPeaceful());
        SMALL_FIREBALL = register("small_fireball", Builder.of(SmallFireball::new, MobCategory.MISC).noLootTable().sized(0.3125f, 0.3125f).clientTrackingRange(4).updateInterval(10));
        SNIFFER = register("sniffer", Builder.of(Sniffer::new, MobCategory.CREATURE).sized(1.9f, 1.75f).eyeHeight(1.05f).passengerAttachments(2.09375f).nameTagOffset(2.05f).clientTrackingRange(10));
        SNOWBALL = register("snowball", Builder.of(Snowball::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));
        SNOW_GOLEM = register("snow_golem", Builder.of(SnowGolem::new, MobCategory.MISC).immuneTo(Blocks.POWDER_SNOW).sized(0.7f, 1.9f).eyeHeight(1.7f).clientTrackingRange(8));
        SPAWNER_MINECART = register("spawner_minecart", Builder.of(MinecartSpawner::new, MobCategory.MISC).noLootTable().sized(0.98f, 0.7f).passengerAttachments(0.1875f).clientTrackingRange(8));
        SPECTRAL_ARROW = register("spectral_arrow", Builder.of(SpectralArrow::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f).eyeHeight(0.13f).clientTrackingRange(4).updateInterval(20));
        SPIDER = register("spider", Builder.of(Spider::new, MobCategory.MONSTER).sized(1.4f, 0.9f).eyeHeight(0.65f).passengerAttachments(0.765f).clientTrackingRange(8).notInPeaceful());
        SPRUCE_BOAT = register("spruce_boat", Builder.of(boatFactory(() -> Items.SPRUCE_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        SPRUCE_CHEST_BOAT = register("spruce_chest_boat", Builder.of(chestBoatFactory(() -> Items.SPRUCE_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        SQUID = register("squid", Builder.of(Squid::new, MobCategory.WATER_CREATURE).sized(0.8f, 0.8f).eyeHeight(0.4f).clientTrackingRange(8));
        STRAY = register("stray", Builder.of(Stray::new, MobCategory.MONSTER).sized(0.6f, 1.99f).eyeHeight(1.74f).ridingOffset(-0.7f).immuneTo(Blocks.POWDER_SNOW).clientTrackingRange(8).notInPeaceful());
        STRIDER = register("strider", Builder.of(Strider::new, MobCategory.CREATURE).fireImmune().sized(0.9f, 1.7f).clientTrackingRange(10));
        TADPOLE = register("tadpole", Builder.of(Tadpole::new, MobCategory.CREATURE).sized(0.4f, 0.3f).eyeHeight(0.19500001f).clientTrackingRange(10));
        TEXT_DISPLAY = register("text_display", Builder.of(Display.TextDisplay::new, MobCategory.MISC).noLootTable().sized(0.0f, 0.0f).clientTrackingRange(10).updateInterval(1));
        TNT = register("tnt", Builder.of(PrimedTnt::new, MobCategory.MISC).noLootTable().fireImmune().sized(0.98f, 0.98f).eyeHeight(0.15f).clientTrackingRange(10).updateInterval(10));
        TNT_MINECART = register("tnt_minecart", Builder.of(MinecartTNT::new, MobCategory.MISC).noLootTable().sized(0.98f, 0.7f).passengerAttachments(0.1875f).clientTrackingRange(8));
        TRADER_LLAMA = register("trader_llama", Builder.of(TraderLlama::new, MobCategory.CREATURE).sized(0.9f, 1.87f).eyeHeight(1.7765f).passengerAttachments(new Vec3(0.0, 1.37, -0.3)).clientTrackingRange(10));
        TRIDENT = register("trident", Builder.of(ThrownTrident::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f).eyeHeight(0.13f).clientTrackingRange(4).updateInterval(20));
        TROPICAL_FISH = register("tropical_fish", Builder.of(TropicalFish::new, MobCategory.WATER_AMBIENT).sized(0.5f, 0.4f).eyeHeight(0.26f).clientTrackingRange(4));
        TURTLE = register("turtle", Builder.of(Turtle::new, MobCategory.CREATURE).sized(1.2f, 0.4f).passengerAttachments(new Vec3(0.0, 0.55625, -0.25)).clientTrackingRange(10));
        VEX = register("vex", Builder.of(Vex::new, MobCategory.MONSTER).fireImmune().sized(0.4f, 0.8f).eyeHeight(0.51875f).passengerAttachments(0.7375f).ridingOffset(0.04f).clientTrackingRange(8).notInPeaceful());
        VILLAGER = register("villager", Builder.of(Villager::new, MobCategory.MISC).sized(0.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(10));
        VINDICATOR = register("vindicator", Builder.of(Vindicator::new, MobCategory.MONSTER).sized(0.6f, 1.95f).passengerAttachments(2.0f).ridingOffset(-0.6f).clientTrackingRange(8).notInPeaceful());
        WANDERING_TRADER = register("wandering_trader", Builder.of(WanderingTrader::new, MobCategory.CREATURE).sized(0.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(10));
        WARDEN = register("warden", Builder.of(Warden::new, MobCategory.MONSTER).sized(0.9f, 2.9f).passengerAttachments(3.15f).attach(EntityAttachment.WARDEN_CHEST, 0.0f, 1.6f, 0.0f).clientTrackingRange(16).fireImmune().notInPeaceful());
        WIND_CHARGE = register("wind_charge", Builder.of(WindCharge::new, MobCategory.MISC).noLootTable().sized(0.3125f, 0.3125f).eyeHeight(0.0f).clientTrackingRange(4).updateInterval(10));
        WITCH = register("witch", Builder.of(Witch::new, MobCategory.MONSTER).sized(0.6f, 1.95f).eyeHeight(1.62f).passengerAttachments(2.2625f).clientTrackingRange(8).notInPeaceful());
        WITHER = register("wither", Builder.of(WitherBoss::new, MobCategory.MONSTER).fireImmune().immuneTo(Blocks.WITHER_ROSE).sized(0.9f, 3.5f).clientTrackingRange(10).notInPeaceful());
        WITHER_SKELETON = register("wither_skeleton", Builder.of(WitherSkeleton::new, MobCategory.MONSTER).fireImmune().immuneTo(Blocks.WITHER_ROSE).sized(0.7f, 2.4f).eyeHeight(2.1f).ridingOffset(-0.875f).clientTrackingRange(8).notInPeaceful());
        WITHER_SKULL = register("wither_skull", Builder.of(WitherSkull::new, MobCategory.MISC).noLootTable().sized(0.3125f, 0.3125f).clientTrackingRange(4).updateInterval(10));
        WOLF = register("wolf", Builder.of(Wolf::new, MobCategory.CREATURE).sized(0.6f, 0.85f).eyeHeight(0.68f).passengerAttachments(new Vec3(0.0, 0.81875, -0.0625)).clientTrackingRange(10));
        ZOGLIN = register("zoglin", Builder.of(Zoglin::new, MobCategory.MONSTER).fireImmune().sized(1.3964844f, 1.4f).passengerAttachments(1.49375f).clientTrackingRange(8).notInPeaceful());
        ZOMBIE = register("zombie", Builder.of(Zombie::new, MobCategory.MONSTER).sized(0.6f, 1.95f).eyeHeight(1.74f).passengerAttachments(2.0125f).ridingOffset(-0.7f).clientTrackingRange(8).notInPeaceful());
        ZOMBIE_HORSE = register("zombie_horse", Builder.of(ZombieHorse::new, MobCategory.MONSTER).sized(1.3964844f, 1.6f).eyeHeight(1.52f).passengerAttachments(1.31875f).clientTrackingRange(10));
        ZOMBIE_NAUTILUS = register("zombie_nautilus", Builder.of(ZombieNautilus::new, MobCategory.MONSTER).sized(0.875f, 0.95f).passengerAttachments(1.1375f).eyeHeight(0.2751f).clientTrackingRange(10));
        ZOMBIE_VILLAGER = register("zombie_villager", Builder.of(ZombieVillager::new, MobCategory.MONSTER).sized(0.6f, 1.95f).passengerAttachments(2.125f).ridingOffset(-0.7f).eyeHeight(1.74f).clientTrackingRange(8).notInPeaceful());
        ZOMBIFIED_PIGLIN = register("zombified_piglin", Builder.of(ZombifiedPiglin::new, MobCategory.MONSTER).fireImmune().sized(0.6f, 1.95f).eyeHeight(1.79f).passengerAttachments(2.0f).ridingOffset(-0.7f).clientTrackingRange(8).notInPeaceful());
        PLAYER = register("player", (Builder<Player>)Builder.createNothing(MobCategory.MISC).noSave().noSummon().sized(0.6f, 1.8f).eyeHeight(1.62f).vehicleAttachment(Avatar.DEFAULT_VEHICLE_ATTACHMENT).clientTrackingRange(32).updateInterval(2));
        FISHING_BOBBER = register("fishing_bobber", Builder.of(FishingHook::new, MobCategory.MISC).noLootTable().noSave().noSummon().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(5));
        OP_ONLY_CUSTOM_DATA = Set.of(EntityType.FALLING_BLOCK, (EntityType<FallingBlockEntity>)EntityType.COMMAND_BLOCK_MINECART, (EntityType<FallingBlockEntity>)EntityType.SPAWNER_MINECART);
    }
    
    public static class Builder<T extends Entity>
    {
        private final EntityFactory<T> factory;
        private final MobCategory category;
        private ImmutableSet<Block> immuneTo;
        private boolean serialize;
        private boolean summon;
        private boolean fireImmune;
        private boolean canSpawnFarFromPlayer;
        private int clientTrackingRange;
        private int updateInterval;
        private EntityDimensions dimensions;
        private float spawnDimensionsScale;
        private EntityAttachments.Builder attachments;
        private FeatureFlagSet requiredFeatures;
        private DependantName<EntityType<?>, Optional<ResourceKey<LootTable>>> lootTable;
        private final DependantName<EntityType<?>, String> descriptionId;
        private boolean allowedInPeaceful;
        
        private Builder(final EntityFactory<T> factory, final MobCategory category) {
            this.immuneTo = ImmutableSet.of();
            this.serialize = true;
            this.summon = true;
            this.clientTrackingRange = 5;
            this.updateInterval = 3;
            this.dimensions = EntityDimensions.scalable(0.6f, 1.8f);
            this.spawnDimensionsScale = 1.0f;
            this.attachments = EntityAttachments.builder();
            this.requiredFeatures = FeatureFlags.VANILLA_SET;
            this.lootTable = (DependantName<EntityType<?>, Optional<ResourceKey<LootTable>>>)(key -> Optional.of(ResourceKey.create((ResourceKey<? extends Registry<Object>>)Registries.LOOT_TABLE, key.identifier().withPrefix("entities/"))));
            this.descriptionId = (DependantName<EntityType<?>, String>)(key -> Util.makeDescriptionId("entity", key.identifier()));
            this.allowedInPeaceful = true;
            this.factory = factory;
            this.category = category;
            this.canSpawnFarFromPlayer = (category == MobCategory.CREATURE || category == MobCategory.MISC);
        }
        
        public static <T extends Entity> Builder<T> of(final EntityFactory<T> factory, final MobCategory category) {
            return new Builder<T>(factory, category);
        }
        
        public static <T extends Entity> Builder<T> createNothing(final MobCategory category) {
            return new Builder<T>((entityType, level) -> null, category);
        }
        
        public Builder<T> sized(final float width, final float height) {
            this.dimensions = EntityDimensions.scalable(width, height);
            return this;
        }
        
        public Builder<T> spawnDimensionsScale(final float spawnDimensionsScale) {
            this.spawnDimensionsScale = spawnDimensionsScale;
            return this;
        }
        
        public Builder<T> eyeHeight(final float eyeHeight) {
            this.dimensions = this.dimensions.withEyeHeight(eyeHeight);
            return this;
        }
        
        public Builder<T> passengerAttachments(final float... attachPoints) {
            for (final float f : attachPoints) {
                this.attachments = this.attachments.attach(EntityAttachment.PASSENGER, 0.0f, f, 0.0f);
            }
            return this;
        }
        
        public Builder<T> passengerAttachments(final Vec3... attachPoints) {
            for (final Vec3 vec3 : attachPoints) {
                this.attachments = this.attachments.attach(EntityAttachment.PASSENGER, vec3);
            }
            return this;
        }
        
        public Builder<T> vehicleAttachment(final Vec3 attachPoint) {
            return this.attach(EntityAttachment.VEHICLE, attachPoint);
        }
        
        public Builder<T> ridingOffset(final float ridingOffset) {
            return this.attach(EntityAttachment.VEHICLE, 0.0f, -ridingOffset, 0.0f);
        }
        
        public Builder<T> nameTagOffset(final float nameTagOffset) {
            return this.attach(EntityAttachment.NAME_TAG, 0.0f, nameTagOffset, 0.0f);
        }
        
        public Builder<T> attach(final EntityAttachment attachment, final float x, final float y, final float z) {
            this.attachments = this.attachments.attach(attachment, x, y, z);
            return this;
        }
        
        public Builder<T> attach(final EntityAttachment attachment, final Vec3 pos) {
            this.attachments = this.attachments.attach(attachment, pos);
            return this;
        }
        
        public Builder<T> noSummon() {
            this.summon = false;
            return this;
        }
        
        public Builder<T> noSave() {
            this.serialize = false;
            return this;
        }
        
        public Builder<T> fireImmune() {
            this.fireImmune = true;
            return this;
        }
        
        public Builder<T> immuneTo(final Block... blocks) {
            this.immuneTo = ImmutableSet.copyOf(blocks);
            return this;
        }
        
        public Builder<T> canSpawnFarFromPlayer() {
            this.canSpawnFarFromPlayer = true;
            return this;
        }
        
        public Builder<T> clientTrackingRange(final int clientTrackingRange) {
            this.clientTrackingRange = clientTrackingRange;
            return this;
        }
        
        public Builder<T> updateInterval(final int updateInterval) {
            this.updateInterval = updateInterval;
            return this;
        }
        
        public Builder<T> requiredFeatures(final FeatureFlag... requiredFeatures) {
            this.requiredFeatures = FeatureFlags.REGISTRY.subset(requiredFeatures);
            return this;
        }
        
        public Builder<T> noLootTable() {
            this.lootTable = DependantName.fixed(Optional.empty());
            return this;
        }
        
        public Builder<T> notInPeaceful() {
            this.allowedInPeaceful = false;
            return this;
        }
        
        public EntityType<T> build(final ResourceKey<EntityType<?>> entityType) {
            if (this.serialize) {
                Util.fetchChoiceType(References.ENTITY_TREE, entityType.identifier().toString());
            }
            return new EntityType<T>(this.factory, this.category, this.serialize, this.summon, this.fireImmune, this.canSpawnFarFromPlayer, this.immuneTo, this.dimensions.withAttachments(this.attachments), this.spawnDimensionsScale, this.clientTrackingRange, this.updateInterval, this.descriptionId.get(entityType), this.lootTable.get(entityType), this.requiredFeatures, this.allowedInPeaceful);
        }
    }
    
    @FunctionalInterface
    public interface EntityFactory<T extends Entity>
    {
        T create(final EntityType<T> p0, final Level p1);
    }
}
