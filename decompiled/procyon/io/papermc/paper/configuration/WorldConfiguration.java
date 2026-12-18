// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration;

import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Holder;
import it.unimi.dsi.fastutil.objects.Reference2LongMap;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import io.papermc.paper.FeatureHooks;
import net.minecraft.core.registries.BuiltInRegistries;
import io.papermc.paper.configuration.type.fallback.AutosavePeriod;
import io.papermc.paper.configuration.legacy.MaxEntityCollisionsInitializer;
import io.papermc.paper.configuration.legacy.RequiresSpigotInitialization;
import io.papermc.paper.configuration.type.BooleanOrDefault;
import java.util.OptionalDouble;
import io.papermc.paper.configuration.type.Duration;
import io.papermc.paper.configuration.type.DurationOrDisabled;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.illager.Vindicator;
import java.util.function.Predicate;
import net.minecraft.world.entity.monster.zombie.Zombie;
import java.util.IdentityHashMap;
import org.spongepowered.configurate.objectmapping.meta.Comment;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.PostProcess;
import org.spongepowered.configurate.serialize.SerializationException;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.stream.Collectors;
import java.util.function.Function;
import net.minecraft.util.Util;
import java.util.Arrays;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.world.level.NaturalSpawner;
import io.papermc.paper.configuration.serializer.NbtPathSerializer;
import java.util.OptionalInt;
import io.papermc.paper.configuration.type.number.BelowZeroToEmpty;
import io.papermc.paper.configuration.type.number.DoubleOr;
import net.minecraft.world.entity.EntityType;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import io.papermc.paper.configuration.type.DespawnRange;
import java.util.Map;
import io.papermc.paper.configuration.mapping.MergeMap;
import net.minecraft.world.entity.MobCategory;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import net.minecraft.commands.arguments.NbtPathArgument;
import io.papermc.paper.configuration.type.fallback.ArrowDespawnRate;
import io.papermc.paper.configuration.type.number.IntOr;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import java.util.List;
import io.papermc.paper.configuration.type.EngineMode;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.Level;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import net.minecraft.resources.Identifier;
import org.spigotmc.SpigotWorldConfig;
import org.slf4j.Logger;

public class WorldConfiguration extends ConfigurationPart
{
    private static final Logger LOGGER;
    static final int CURRENT_VERSION = 31;
    private final transient SpigotWorldConfig spigotConfig;
    private final transient Identifier worldKey;
    @Setting("_version")
    public int version;
    public Anticheat anticheat;
    public Entities entities;
    public Lootables lootables;
    public MaxGrowthHeight maxGrowthHeight;
    public Scoreboards scoreboards;
    public Environment environment;
    public Spawn spawn;
    public Maps maps;
    public Fixes fixes;
    public UnsupportedSettings unsupportedSettings;
    public Hopper hopper;
    public Collisions collisions;
    public Chunks chunks;
    public FishingTimeRange fishingTimeRange;
    public TickRates tickRates;
    @Setting("feature-seeds")
    public FeatureSeeds featureSeeds;
    public CommandBlocks commandBlocks;
    public Misc misc;
    
    WorldConfiguration(final SpigotWorldConfig spigotConfig, final Identifier worldKey) {
        this.version = 31;
        this.spigotConfig = spigotConfig;
        this.worldKey = worldKey;
    }
    
    public void updateConfigs(final Level level) {
        level.disableThunder = this.environment.disableThunder;
        level.updatePathfindingOnBlockUpdate = this.misc.updatePathfindingOnBlockUpdate;
        level.autoSaveInterval = this.chunks.autoSaveInterval.value();
        level.fixedChunkInhabitedTime = this.chunks.fixedChunkInhabitedTime;
        level.maxAutoSaveChunksPerTick = this.chunks.maxAutoSaveChunksPerTick;
        level.tickMarkers = this.entities.markers.tick;
        level.disableIceAndSnow = this.environment.disableIceAndSnow;
        level.hasLimitedSensors = !this.tickRates.sensor.isEmpty();
        level.hasLimitedBehaviors = !this.tickRates.behavior.isEmpty();
    }
    
    public boolean isDefault() {
        return this.worldKey.equals(Configurations.WORLD_DEFAULTS_KEY);
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
    
    public class Anticheat extends ConfigurationPart
    {
        public AntiXray antiXray;
        
        public Anticheat(final WorldConfiguration this$0) {
        }
        
        public class AntiXray extends ConfigurationPart
        {
            public boolean enabled;
            public EngineMode engineMode;
            public int maxBlockHeight;
            public int updateRadius;
            public boolean lavaObscures;
            public boolean usePermission;
            public List<Block> hiddenBlocks;
            public List<Block> replacementBlocks;
            
            public AntiXray(final Anticheat this$1) {
                this.enabled = false;
                this.engineMode = EngineMode.HIDE;
                this.maxBlockHeight = 64;
                this.updateRadius = 2;
                this.lavaObscures = false;
                this.usePermission = false;
                this.hiddenBlocks = List.of(new Block[] { Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE, Blocks.RAW_COPPER_BLOCK, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, Blocks.RAW_IRON_BLOCK, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE, Blocks.MOSSY_COBBLESTONE, Blocks.OBSIDIAN, Blocks.CHEST, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE, Blocks.CLAY, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE, Blocks.ENDER_CHEST });
                this.replacementBlocks = List.of(Blocks.STONE, Blocks.OAK_PLANKS, Blocks.DEEPSLATE);
            }
        }
    }
    
    public class Entities extends ConfigurationPart
    {
        public MobEffects mobEffects;
        public ArmorStands armorStands;
        public Markers markers;
        public Sniffer sniffer;
        public Spawning spawning;
        public Behavior behavior;
        public TrackingRangeY trackingRangeY;
        
        public class MobEffects extends ConfigurationPart
        {
            public boolean spidersImmuneToPoisonEffect;
            public ImmuneToWitherEffect immuneToWitherEffect;
            
            public MobEffects(final Entities this$1) {
                this.spidersImmuneToPoisonEffect = true;
            }
            
            public class ImmuneToWitherEffect extends ConfigurationPart
            {
                public boolean wither;
                public boolean witherSkeleton;
                
                public ImmuneToWitherEffect(final MobEffects this$2) {
                    this.wither = true;
                    this.witherSkeleton = true;
                }
            }
        }
        
        public class ArmorStands extends ConfigurationPart
        {
            public boolean doCollisionEntityLookups;
            public boolean tick;
            
            public ArmorStands(final Entities this$1) {
                this.doCollisionEntityLookups = true;
                this.tick = true;
            }
        }
        
        public class Markers extends ConfigurationPart
        {
            public boolean tick;
            
            public Markers(final Entities this$1) {
                this.tick = true;
            }
        }
        
        public class Sniffer extends ConfigurationPart
        {
            public IntOr.Default hatchTime;
            public IntOr.Default boostedHatchTime;
            
            public Sniffer(final Entities this$1) {
                this.hatchTime = IntOr.Default.USE_DEFAULT;
                this.boostedHatchTime = IntOr.Default.USE_DEFAULT;
            }
        }
        
        public class Spawning extends ConfigurationPart
        {
            public ArrowDespawnRate nonPlayerArrowDespawnRate;
            public ArrowDespawnRate creativeArrowDespawnRate;
            public IntOr.Disabled maxArrowDespawnInvulnerability;
            public boolean filterBadTileEntityNbtFromFallingBlocks;
            public List<NbtPathArgument.NbtPath> filteredEntityTagNbtPaths;
            public boolean disableMobSpawnerSpawnEggTransformation;
            public boolean perPlayerMobSpawns;
            public boolean scanForLegacyEnderDragon;
            @MergeMap
            public Reference2IntMap<MobCategory> spawnLimits;
            @MergeMap
            public Map<MobCategory, DespawnRangePair> despawnRanges;
            public DespawnRange.Shape despawnRangeShape;
            @MergeMap
            public Reference2IntMap<MobCategory> ticksPerSpawn;
            public Reference2ObjectMap<EntityType<?>, IntOr.Disabled> despawnTime;
            public WaterAnimalSpawnHeight wateranimalSpawnHeight;
            public SlimeSpawnHeight slimeSpawnHeight;
            public WanderingTrader wanderingTrader;
            public boolean allChunksAreSlimeChunks;
            @BelowZeroToEmpty
            public DoubleOr.Default skeletonHorseThunderSpawnChance;
            public boolean ironGolemsCanSpawnInAir;
            public boolean countAllMobsForSpawning;
            @BelowZeroToEmpty
            public IntOr.Default monsterSpawnMaxLightLevel;
            public DuplicateUUID duplicateUuid;
            public AltItemDespawnRate altItemDespawnRate;
            
            public Spawning() {
                this.nonPlayerArrowDespawnRate = ArrowDespawnRate.def(WorldConfiguration.this.spigotConfig);
                this.creativeArrowDespawnRate = ArrowDespawnRate.def(WorldConfiguration.this.spigotConfig);
                this.maxArrowDespawnInvulnerability = new IntOr.Disabled(OptionalInt.of(200));
                this.filterBadTileEntityNbtFromFallingBlocks = true;
                this.filteredEntityTagNbtPaths = NbtPathSerializer.fromString(List.of("Pos", "Motion", "sleeping_pos"));
                this.disableMobSpawnerSpawnEggTransformation = false;
                this.perPlayerMobSpawns = true;
                this.scanForLegacyEnderDragon = true;
                this.spawnLimits = Util.make(new Reference2IntOpenHashMap(NaturalSpawner.SPAWNING_CATEGORIES.length), map -> Arrays.stream(NaturalSpawner.SPAWNING_CATEGORIES).forEach(mobCategory -> map.put(mobCategory, -1)));
                this.despawnRanges = Arrays.stream(MobCategory.values()).collect(Collectors.toMap((Function<? super MobCategory, ? extends MobCategory>)Function.identity(), category -> DespawnRangePair.createDefault()));
                this.despawnRangeShape = DespawnRange.Shape.ELLIPSOID;
                this.ticksPerSpawn = Util.make(new Reference2IntOpenHashMap(NaturalSpawner.SPAWNING_CATEGORIES.length), map -> Arrays.stream(NaturalSpawner.SPAWNING_CATEGORIES).forEach(mobCategory -> map.put(mobCategory, -1)));
                this.despawnTime = Util.make(new Reference2ObjectOpenHashMap(), map -> {
                    map.put(EntityType.SNOWBALL, IntOr.Disabled.DISABLED);
                    map.put(EntityType.LLAMA_SPIT, IntOr.Disabled.DISABLED);
                    return;
                });
                this.allChunksAreSlimeChunks = false;
                this.skeletonHorseThunderSpawnChance = DoubleOr.Default.USE_DEFAULT;
                this.ironGolemsCanSpawnInAir = false;
                this.countAllMobsForSpawning = false;
                this.monsterSpawnMaxLightLevel = IntOr.Default.USE_DEFAULT;
            }
            
            @PostProcess
            public void precomputeDespawnDistances() throws SerializationException {
                for (final Map.Entry<MobCategory, DespawnRangePair> entry : this.despawnRanges.entrySet()) {
                    final MobCategory category = entry.getKey();
                    final DespawnRangePair range = entry.getValue();
                    range.hard().preComputed(category.getDespawnDistance(), category.getSerializedName());
                    range.soft().preComputed(category.getNoDespawnDistance(), category.getSerializedName());
                }
            }
            
            @ConfigSerializable
            record DespawnRangePair(@Required DespawnRange hard, @Required DespawnRange soft) {
                public static DespawnRangePair createDefault() {
                    return new DespawnRangePair(new DespawnRange(IntOr.Default.USE_DEFAULT), new DespawnRange(IntOr.Default.USE_DEFAULT));
                }
            }
            
            public class WaterAnimalSpawnHeight extends ConfigurationPart
            {
                public IntOr.Default maximum;
                public IntOr.Default minimum;
                
                public WaterAnimalSpawnHeight(final Spawning this$2) {
                    this.maximum = IntOr.Default.USE_DEFAULT;
                    this.minimum = IntOr.Default.USE_DEFAULT;
                }
            }
            
            public class SlimeSpawnHeight extends ConfigurationPart
            {
                public SurfaceSpawnableSlimeBiome surfaceBiome;
                public SlimeChunk slimeChunk;
                
                public SlimeSpawnHeight(final Spawning this$2) {
                }
                
                public class SurfaceSpawnableSlimeBiome extends ConfigurationPart
                {
                    public double maximum;
                    public double minimum;
                    
                    public SurfaceSpawnableSlimeBiome(final SlimeSpawnHeight this$3) {
                        this.maximum = 70.0;
                        this.minimum = 50.0;
                    }
                }
                
                public class SlimeChunk extends ConfigurationPart
                {
                    public double maximum;
                    
                    public SlimeChunk(final SlimeSpawnHeight this$3) {
                        this.maximum = 40.0;
                    }
                }
            }
            
            public class WanderingTrader extends ConfigurationPart
            {
                public int spawnMinuteLength;
                public int spawnDayLength;
                public int spawnChanceFailureIncrement;
                public int spawnChanceMin;
                public int spawnChanceMax;
                
                public WanderingTrader(final Spawning this$2) {
                    this.spawnMinuteLength = 1200;
                    this.spawnDayLength = 24000;
                    this.spawnChanceFailureIncrement = 25;
                    this.spawnChanceMin = 25;
                    this.spawnChanceMax = 75;
                }
            }
            
            public class DuplicateUUID extends ConfigurationPart
            {
                public DuplicateUUIDMode mode;
                public int safeRegenDeleteRange;
                
                public DuplicateUUID(final Spawning this$2) {
                    this.mode = DuplicateUUIDMode.SAFE_REGEN;
                    this.safeRegenDeleteRange = 32;
                }
                
                public enum DuplicateUUIDMode
                {
                    SAFE_REGEN, 
                    DELETE, 
                    NOTHING, 
                    WARN;
                }
            }
            
            public class AltItemDespawnRate extends ConfigurationPart
            {
                public boolean enabled;
                public Reference2IntMap<Item> items;
                
                public AltItemDespawnRate(final Spawning this$2) {
                    this.enabled = false;
                    this.items = new Reference2IntOpenHashMap<Item>((Map<? extends Item, ? extends Integer>)Map.of(Items.COBBLESTONE, 300));
                }
            }
        }
        
        public class Behavior extends ConfigurationPart
        {
            public boolean disableChestCatDetection;
            public boolean spawnerNerfedMobsShouldJump;
            public int experienceMergeMaxValue;
            public boolean shouldRemoveDragon;
            public boolean zombiesTargetTurtleEggs;
            public boolean piglinsGuardChests;
            public double babyZombieMovementModifier;
            public boolean allowSpiderWorldBorderClimbing;
            private static final List<EntityType<?>> ZOMBIE_LIKE;
            @MergeMap
            public Map<EntityType<?>, List<Difficulty>> doorBreakingDifficulty;
            public boolean disableCreeperLingeringEffect;
            public boolean enderDragonsDeathAlwaysPlacesDragonEgg;
            public boolean phantomsDoNotSpawnOnCreativePlayers;
            public boolean phantomsOnlyAttackInsomniacs;
            public int playerInsomniaStartTicks;
            public int phantomsSpawnAttemptMinSeconds;
            public int phantomsSpawnAttemptMaxSeconds;
            public boolean parrotsAreUnaffectedByPlayerMovement;
            @BelowZeroToEmpty
            public DoubleOr.Default zombieVillagerInfectionChance;
            public MobsCanAlwaysPickUpLoot mobsCanAlwaysPickUpLoot;
            public boolean disablePlayerCrits;
            public boolean nerfPigmenFromNetherPortals;
            @Comment("Prevents merging items that are not on the same y level, preventing potential visual artifacts.")
            public boolean onlyMergeItemsHorizontally;
            public PillagerPatrols pillagerPatrols;
            @Comment("Adds a cooldown to bees being released after a failed release, which can occur if the hive is blocked or it being night.")
            public boolean cooldownFailedBeehiveReleases;
            @Comment("The delay before retrying POI acquisition when entity navigation is stuck. This will reduce pathfinding performance impact. Measured in ticks.")
            public IntOr.Disabled stuckEntityPoiRetryDelay;
            
            public Behavior(final Entities this$1) {
                this.disableChestCatDetection = false;
                this.spawnerNerfedMobsShouldJump = false;
                this.experienceMergeMaxValue = -1;
                this.shouldRemoveDragon = false;
                this.zombiesTargetTurtleEggs = true;
                this.piglinsGuardChests = true;
                this.babyZombieMovementModifier = 0.5;
                this.allowSpiderWorldBorderClimbing = true;
                this.doorBreakingDifficulty = Util.make(new IdentityHashMap(), map -> {
                    Behavior.ZOMBIE_LIKE.iterator();
                    final Iterator iterator;
                    while (iterator.hasNext()) {
                        final EntityType<?> type = iterator.next();
                        map.put(type, Arrays.stream(Difficulty.values()).filter(Zombie.DOOR_BREAKING_PREDICATE).toList());
                    }
                    map.put(EntityType.VINDICATOR, Arrays.stream(Difficulty.values()).filter(Vindicator.DOOR_BREAKING_PREDICATE).toList());
                    return;
                });
                this.disableCreeperLingeringEffect = false;
                this.enderDragonsDeathAlwaysPlacesDragonEgg = false;
                this.phantomsDoNotSpawnOnCreativePlayers = true;
                this.phantomsOnlyAttackInsomniacs = true;
                this.playerInsomniaStartTicks = 72000;
                this.phantomsSpawnAttemptMinSeconds = 60;
                this.phantomsSpawnAttemptMaxSeconds = 119;
                this.parrotsAreUnaffectedByPlayerMovement = false;
                this.zombieVillagerInfectionChance = DoubleOr.Default.USE_DEFAULT;
                this.disablePlayerCrits = false;
                this.nerfPigmenFromNetherPortals = false;
                this.onlyMergeItemsHorizontally = false;
                this.cooldownFailedBeehiveReleases = true;
                this.stuckEntityPoiRetryDelay = new IntOr.Disabled(OptionalInt.of(200));
            }
            
            static {
                ZOMBIE_LIKE = List.of(EntityType.ZOMBIE, (EntityType<Zombie>)EntityType.HUSK, (EntityType<Zombie>)EntityType.ZOMBIE_VILLAGER, (EntityType<Zombie>)EntityType.ZOMBIFIED_PIGLIN);
            }
            
            public class MobsCanAlwaysPickUpLoot extends ConfigurationPart
            {
                public boolean zombies;
                public boolean skeletons;
                
                public MobsCanAlwaysPickUpLoot(final Behavior this$2) {
                    this.zombies = false;
                    this.skeletons = false;
                }
            }
            
            public class PillagerPatrols extends ConfigurationPart
            {
                public boolean disable;
                public double spawnChance;
                public SpawnDelay spawnDelay;
                public Start start;
                
                public PillagerPatrols(final Behavior this$2) {
                    this.disable = false;
                    this.spawnChance = 0.2;
                }
                
                public class SpawnDelay extends ConfigurationPart
                {
                    public boolean perPlayer;
                    public int ticks;
                    
                    public SpawnDelay(final PillagerPatrols this$3) {
                        this.perPlayer = false;
                        this.ticks = 12000;
                    }
                }
                
                public class Start extends ConfigurationPart
                {
                    public boolean perPlayer;
                    public int day;
                    
                    public Start(final PillagerPatrols this$3) {
                        this.perPlayer = false;
                        this.day = 5;
                    }
                }
            }
        }
        
        public class TrackingRangeY extends ConfigurationPart
        {
            public boolean enabled;
            public IntOr.Default player;
            public IntOr.Default animal;
            public IntOr.Default monster;
            public IntOr.Default misc;
            public IntOr.Default display;
            public IntOr.Default other;
            
            public TrackingRangeY(final Entities this$1) {
                this.enabled = false;
                this.player = IntOr.Default.USE_DEFAULT;
                this.animal = IntOr.Default.USE_DEFAULT;
                this.monster = IntOr.Default.USE_DEFAULT;
                this.misc = IntOr.Default.USE_DEFAULT;
                this.display = IntOr.Default.USE_DEFAULT;
                this.other = IntOr.Default.USE_DEFAULT;
            }
            
            public int get(final Entity entity, final int def) {
                if (entity instanceof EnderDragon) {
                    return -1;
                }
                if (entity instanceof Display) {
                    return this.display.or(def);
                }
                if (entity instanceof Player) {
                    return this.player.or(def);
                }
                if (entity instanceof HangingEntity || entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
                    return this.misc.or(def);
                }
                switch (entity.activationType) {
                    case ANIMAL:
                    case WATER:
                    case VILLAGER: {
                        return this.animal.or(def);
                    }
                    case MONSTER:
                    case FLYING_MONSTER:
                    case RAIDER: {
                        return this.monster.or(def);
                    }
                    default: {
                        return this.other.or(def);
                    }
                }
            }
        }
    }
    
    public class Lootables extends ConfigurationPart
    {
        public boolean autoReplenish;
        public boolean restrictPlayerReloot;
        public DurationOrDisabled restrictPlayerRelootTime;
        public boolean resetSeedOnFill;
        public int maxRefills;
        public Duration refreshMin;
        public Duration refreshMax;
        public boolean retainUnlootedShulkerBoxLootTableOnNonPlayerBreak;
        
        public Lootables(final WorldConfiguration this$0) {
            this.autoReplenish = false;
            this.restrictPlayerReloot = true;
            this.restrictPlayerRelootTime = DurationOrDisabled.USE_DISABLED;
            this.resetSeedOnFill = true;
            this.maxRefills = -1;
            this.refreshMin = Duration.of("12h");
            this.refreshMax = Duration.of("2d");
            this.retainUnlootedShulkerBoxLootTableOnNonPlayerBreak = true;
        }
    }
    
    public class MaxGrowthHeight extends ConfigurationPart
    {
        public int cactus;
        public int reeds;
        public Bamboo bamboo;
        
        public MaxGrowthHeight(final WorldConfiguration this$0) {
            this.cactus = 3;
            this.reeds = 3;
        }
        
        public class Bamboo extends ConfigurationPart
        {
            public int max;
            public int min;
            
            public Bamboo(final MaxGrowthHeight this$1) {
                this.max = 16;
                this.min = 11;
            }
        }
    }
    
    public class Scoreboards extends ConfigurationPart
    {
        public boolean allowNonPlayerEntitiesOnScoreboards;
        public boolean useVanillaWorldScoreboardNameColoring;
        
        public Scoreboards(final WorldConfiguration this$0) {
            this.allowNonPlayerEntitiesOnScoreboards = true;
            this.useVanillaWorldScoreboardNameColoring = false;
        }
    }
    
    public class Environment extends ConfigurationPart
    {
        public boolean disableThunder;
        public boolean disableIceAndSnow;
        public boolean optimizeExplosions;
        public boolean disableExplosionKnockback;
        public boolean generateFlatBedrock;
        public FrostedIce frostedIce;
        public DoubleOr.Disabled voidDamageAmount;
        public double voidDamageMinBuildHeightOffset;
        public TreasureMaps treasureMaps;
        public int fireTickDelay;
        public int waterOverLavaFlowSpeed;
        public int portalSearchRadius;
        public int portalCreateRadius;
        public boolean portalSearchVanillaDimensionScaling;
        public IntOr.Disabled netherCeilingVoidDamageHeight;
        public int maxFluidTicks;
        public int maxBlockTicks;
        public boolean locateStructuresOutsideWorldBorder;
        
        public Environment(final WorldConfiguration this$0) {
            this.disableThunder = false;
            this.disableIceAndSnow = false;
            this.optimizeExplosions = false;
            this.disableExplosionKnockback = false;
            this.generateFlatBedrock = false;
            this.voidDamageAmount = new DoubleOr.Disabled(OptionalDouble.of(4.0));
            this.voidDamageMinBuildHeightOffset = -64.0;
            this.fireTickDelay = 30;
            this.waterOverLavaFlowSpeed = 5;
            this.portalSearchRadius = 128;
            this.portalCreateRadius = 16;
            this.portalSearchVanillaDimensionScaling = true;
            this.netherCeilingVoidDamageHeight = IntOr.Disabled.DISABLED;
            this.maxFluidTicks = 65536;
            this.maxBlockTicks = 65536;
            this.locateStructuresOutsideWorldBorder = false;
        }
        
        public class FrostedIce extends ConfigurationPart
        {
            public boolean enabled;
            public Delay delay;
            
            public FrostedIce(final Environment this$1) {
                this.enabled = true;
            }
            
            public class Delay extends ConfigurationPart
            {
                public int min;
                public int max;
                
                public Delay(final FrostedIce this$2) {
                    this.min = 20;
                    this.max = 40;
                }
            }
        }
        
        public class TreasureMaps extends ConfigurationPart
        {
            public boolean enabled;
            @NestedSetting({ "find-already-discovered", "villager-trade" })
            public boolean findAlreadyDiscoveredVillager;
            @NestedSetting({ "find-already-discovered", "loot-tables" })
            public BooleanOrDefault findAlreadyDiscoveredLootTable;
            
            public TreasureMaps(final Environment this$1) {
                this.enabled = true;
                this.findAlreadyDiscoveredVillager = false;
                this.findAlreadyDiscoveredLootTable = BooleanOrDefault.USE_DEFAULT;
            }
        }
    }
    
    public class Spawn extends ConfigurationPart
    {
        public boolean allowUsingSignsInsideSpawnProtection;
        
        public Spawn(final WorldConfiguration this$0) {
            this.allowUsingSignsInsideSpawnProtection = false;
        }
    }
    
    public class Maps extends ConfigurationPart
    {
        public int itemFrameCursorLimit;
        public int itemFrameCursorUpdateInterval;
        
        public Maps(final WorldConfiguration this$0) {
            this.itemFrameCursorLimit = 128;
            this.itemFrameCursorUpdateInterval = 10;
        }
    }
    
    public class Fixes extends ConfigurationPart
    {
        public boolean fixItemsMergingThroughWalls;
        public boolean disableUnloadedChunkEnderpearlExploit;
        public boolean preventTntFromMovingInWater;
        public boolean splitOverstackedLoot;
        public IntOr.Disabled fallingBlockHeightNerf;
        public IntOr.Disabled tntEntityHeightNerf;
        
        public Fixes(final WorldConfiguration this$0) {
            this.fixItemsMergingThroughWalls = false;
            this.disableUnloadedChunkEnderpearlExploit = false;
            this.preventTntFromMovingInWater = false;
            this.splitOverstackedLoot = true;
            this.fallingBlockHeightNerf = IntOr.Disabled.DISABLED;
            this.tntEntityHeightNerf = IntOr.Disabled.DISABLED;
        }
    }
    
    public class UnsupportedSettings extends ConfigurationPart
    {
        public boolean fixInvulnerableEndCrystalExploit;
        public boolean disableWorldTickingWhenEmpty;
        
        public UnsupportedSettings(final WorldConfiguration this$0) {
            this.fixInvulnerableEndCrystalExploit = true;
            this.disableWorldTickingWhenEmpty = false;
        }
    }
    
    public class Hopper extends ConfigurationPart
    {
        public boolean cooldownWhenFull;
        public boolean disableMoveEvent;
        public boolean ignoreOccludingBlocks;
        
        public Hopper(final WorldConfiguration this$0) {
            this.cooldownWhenFull = true;
            this.disableMoveEvent = false;
            this.ignoreOccludingBlocks = false;
        }
    }
    
    public class Collisions extends ConfigurationPart
    {
        public boolean onlyPlayersCollide;
        public boolean allowVehicleCollisions;
        public boolean fixClimbingBypassingCrammingRule;
        @RequiresSpigotInitialization(MaxEntityCollisionsInitializer.class)
        public int maxEntityCollisions;
        public boolean allowPlayerCrammingDamage;
        
        public Collisions(final WorldConfiguration this$0) {
            this.onlyPlayersCollide = false;
            this.allowVehicleCollisions = true;
            this.fixClimbingBypassingCrammingRule = false;
            this.maxEntityCollisions = 8;
            this.allowPlayerCrammingDamage = false;
        }
    }
    
    public class Chunks extends ConfigurationPart
    {
        public AutosavePeriod autoSaveInterval;
        public int maxAutoSaveChunksPerTick;
        public int fixedChunkInhabitedTime;
        public boolean preventMovingIntoUnloadedChunks;
        public Duration delayChunkUnloadsBy;
        public Reference2IntMap<EntityType<?>> entityPerChunkSaveLimit;
        public boolean flushRegionsOnSave;
        
        public Chunks(final WorldConfiguration this$0) {
            this.autoSaveInterval = AutosavePeriod.def();
            this.maxAutoSaveChunksPerTick = 24;
            this.fixedChunkInhabitedTime = -1;
            this.preventMovingIntoUnloadedChunks = false;
            this.delayChunkUnloadsBy = Duration.of("10s");
            this.entityPerChunkSaveLimit = Util.make(new Reference2IntOpenHashMap(BuiltInRegistries.ENTITY_TYPE.size()), map -> {
                map.defaultReturnValue(-1);
                map.put(EntityType.EXPERIENCE_ORB, -1);
                map.put(EntityType.SNOWBALL, -1);
                map.put(EntityType.ENDER_PEARL, -1);
                map.put(EntityType.ARROW, -1);
                map.put(EntityType.FIREBALL, -1);
                map.put(EntityType.SMALL_FIREBALL, -1);
                return;
            });
            this.flushRegionsOnSave = false;
        }
        
        @PostProcess
        private void postProcess() {
            FeatureHooks.setPlayerChunkUnloadDelay(this.delayChunkUnloadsBy.ticks());
        }
    }
    
    public class FishingTimeRange extends ConfigurationPart
    {
        public int minimum;
        public int maximum;
        
        public FishingTimeRange(final WorldConfiguration this$0) {
            this.minimum = 100;
            this.maximum = 600;
        }
    }
    
    public class TickRates extends ConfigurationPart
    {
        public int grassSpread;
        public int containerUpdate;
        public int mobSpawner;
        public int wetFarmland;
        public int dryFarmland;
        public Table<EntityType<?>, String, Integer> sensor;
        public Table<EntityType<?>, String, Integer> behavior;
        
        public TickRates(final WorldConfiguration this$0) {
            this.grassSpread = 1;
            this.containerUpdate = 1;
            this.mobSpawner = 1;
            this.wetFarmland = 1;
            this.dryFarmland = 1;
            this.sensor = Util.make((Table<EntityType<?>, String, Integer>)HashBasedTable.create(), table -> table.put(EntityType.VILLAGER, "secondarypoisensor", 40));
            this.behavior = Util.make((Table<EntityType<?>, String, Integer>)HashBasedTable.create(), table -> table.put(EntityType.VILLAGER, "validatenearbypoi", -1));
        }
    }
    
    public class FeatureSeeds extends ConfigurationPart
    {
        @Setting("generate-random-seeds-for-all")
        public boolean generateRandomSeedsForAll;
        @Setting("features")
        public Reference2LongMap<Holder<ConfiguredFeature<?, ?>>> features;
        
        public FeatureSeeds(final WorldConfiguration this$0) {
            this.generateRandomSeedsForAll = false;
            this.features = new Reference2LongOpenHashMap<Holder<ConfiguredFeature<?, ?>>>();
        }
        
        @PostProcess
        private void postProcess() {
            this.features.defaultReturnValue(-1L);
        }
    }
    
    public class CommandBlocks extends ConfigurationPart
    {
        public int permissionsLevel;
        public boolean forceFollowPermLevel;
        
        public CommandBlocks(final WorldConfiguration this$0) {
            this.permissionsLevel = 2;
            this.forceFollowPermLevel = true;
        }
    }
    
    public class Misc extends ConfigurationPart
    {
        public boolean updatePathfindingOnBlockUpdate;
        public boolean showSignClickCommandFailureMsgsToPlayer;
        public RedstoneImplementation redstoneImplementation;
        public AlternateCurrentUpdateOrder alternateCurrentUpdateOrder;
        public boolean disableEndCredits;
        public DoubleOr.Default maxLeashDistance;
        public boolean disableSprintInterruptionOnAttack;
        public boolean disableRelativeProjectileVelocity;
        public boolean legacyEnderPearlBehavior;
        public boolean allowRemoteEnderDragonRespawning;
        
        public Misc(final WorldConfiguration this$0) {
            this.updatePathfindingOnBlockUpdate = true;
            this.showSignClickCommandFailureMsgsToPlayer = false;
            this.redstoneImplementation = RedstoneImplementation.VANILLA;
            this.alternateCurrentUpdateOrder = AlternateCurrentUpdateOrder.HORIZONTAL_FIRST_OUTWARD;
            this.disableEndCredits = false;
            this.maxLeashDistance = DoubleOr.Default.USE_DEFAULT;
            this.disableSprintInterruptionOnAttack = false;
            this.disableRelativeProjectileVelocity = false;
            this.legacyEnderPearlBehavior = false;
            this.allowRemoteEnderDragonRespawning = false;
        }
        
        public enum RedstoneImplementation
        {
            VANILLA, 
            EIGENCRAFT, 
            ALTERNATE_CURRENT;
        }
        
        public enum AlternateCurrentUpdateOrder
        {
            HORIZONTAL_FIRST_OUTWARD, 
            HORIZONTAL_FIRST_INWARD, 
            VERTICAL_FIRST_OUTWARD, 
            VERTICAL_FIRST_INWARD;
        }
    }
}
