// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import alternate.current.wire.WireHandler;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.CrashReportDetail;
import java.util.Objects;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.TickRateManager;
import java.util.UUID;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.util.AbortableIterationConsumer;
import org.apache.commons.lang3.mutable.MutableBoolean;
import java.util.Iterator;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.entity.EntityTypeTest;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import java.io.IOException;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.Event;
import com.destroystokyo.paper.exception.ServerException;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerInternalException;
import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.material.Fluids;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;
import ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.BaseFireBlock;
import com.destroystokyo.paper.event.block.BlockDestroyEvent;
import net.minecraft.world.item.ItemStack;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.block.CapturedBlockState;
import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.world.level.block.Block;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.HitResult;
import net.minecraft.server.MinecraftServer;
import org.bukkit.entity.Player;
import net.minecraft.server.level.ServerPlayer;
import io.papermc.paper.antixray.ChunkPacketBlockControllerAntiXray;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.block.RedStoneWireBlock;
import com.universeprojects.config.UniverseConfig;
import java.util.HashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import ca.spottedleaf.moonrise.common.util.ThreadUnsafeRandom;
import net.minecraft.world.level.levelgen.RandomSupport;
import com.google.common.collect.Lists;
import com.universeprojects.util.collection.lists.BlockEntityTickersList;
import io.papermc.paper.configuration.WorldConfigsCache;
import java.util.concurrent.Executor;
import java.util.function.Function;
import org.bukkit.World;
import org.bukkit.generator.BiomeProvider;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Position;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.shapes.BooleanOp;
import java.util.Collection;
import java.util.function.BiPredicate;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.state.BlockState;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.ChunkSource;
import ca.spottedleaf.concurrentutil.function.BiLong1Function;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import com.universeprojects.util.collection.lists.SimpleItemEntityList;
import com.universeprojects.util.collection.lists.SimpleEntityList;
import net.minecraft.world.entity.Entity;
import java.util.function.Predicate;
import net.minecraft.world.phys.AABB;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.dfl.DefaultEntityLookup;
import net.minecraft.world.level.dimension.LevelStem;
import org.bukkit.craftbukkit.util.CraftSpawnCategory;
import org.bukkit.entity.SpawnCategory;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftServer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup;
import io.papermc.paper.redstone.RedstoneWireTurbo;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import io.papermc.paper.configuration.type.DespawnRange;
import io.papermc.paper.configuration.WorldConfiguration;
import org.spigotmc.SpigotWorldConfig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.craftbukkit.block.CraftBlockState;
import net.minecraft.core.BlockPos;
import java.util.Map;
import com.universeprojects.util.collection.maps.DespawnMap;
import ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.craftbukkit.CraftWorld;
import purpur.PurpurWorldConfig;
import io.papermc.paper.antixray.ChunkPacketBlockController;
import com.universeprojects.util.collection.maps.TickableChunksMap;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import java.util.List;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.util.random.WeightedList;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.Codec;
import ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemEntityGetter;
import ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel;

public abstract class Level implements LevelAccessor, AutoCloseable, ChunkSystemLevel, ChunkSystemEntityGetter
{
    public static final Codec<ResourceKey<Level>> RESOURCE_KEY_CODEC;
    public static final ResourceKey<Level> OVERWORLD;
    public static final ResourceKey<Level> NETHER;
    public static final ResourceKey<Level> END;
    public static ResourceKey<Level> SPOOF;
    public final boolean isSpoofDimension;
    public static final int MAX_LEVEL_SIZE = 30000000;
    public static final int LONG_PARTICLE_CLIP_RANGE = 512;
    public static final int SHORT_PARTICLE_CLIP_RANGE = 32;
    public static final int MAX_BRIGHTNESS = 15;
    public static final int MAX_ENTITY_SPAWN_Y = 20000000;
    public static final int MIN_ENTITY_SPAWN_Y = -20000000;
    public static final WeightedList<ExplosionParticleInfo> DEFAULT_EXPLOSION_BLOCK_PARTICLES;
    public final List<TickingBlockEntity> blockEntityTickers;
    protected final CollectingNeighborUpdater neighborUpdater;
    private final List<TickingBlockEntity> pendingBlockEntityTickers;
    private boolean tickingBlockEntities;
    public final Thread thread;
    private final boolean isDebug;
    private int skyDarken;
    protected int randValue;
    protected final int addend = 1013904223;
    protected float oRainLevel;
    public float rainLevel;
    protected float oThunderLevel;
    public float thunderLevel;
    public final RandomSource random;
    @Deprecated
    private final RandomSource threadSafeRandom;
    private final Holder<DimensionType> dimensionTypeRegistration;
    public final WritableLevelData levelData;
    private final boolean isClientSide;
    private final BiomeManager biomeManager;
    private final ResourceKey<Level> dimension;
    private final RegistryAccess registryAccess;
    private final DamageSources damageSources;
    private final PalettedContainerFactory palettedContainerFactory;
    private long subTickCount;
    public final TickableChunksMap natureSpawnChunkMap;
    public final ChunkPacketBlockController chunkPacketBlockController;
    public final PurpurWorldConfig purpurConfig;
    private final CraftWorld world;
    public ChunkGenerator generator;
    public final SimpleThreadUnsafeRandom simpleRandom;
    public final DespawnMap despawnMap;
    public boolean captureBlockStates;
    public boolean captureTreeGeneration;
    public Map<BlockPos, CraftBlockState> capturedBlockStates;
    public Map<BlockPos, BlockEntity> capturedTileEntities;
    public List<ItemEntity> captureDrops;
    public final long[] ticksPerSpawnCategory;
    public int wakeupInactiveRemainingAnimals;
    public int wakeupInactiveRemainingFlying;
    public int wakeupInactiveRemainingMonsters;
    public int wakeupInactiveRemainingVillagers;
    public boolean populating;
    public final SpigotWorldConfig spigotConfig;
    public final boolean hasSkyLight;
    private final WorldConfiguration paperConfig;
    public boolean disableThunder;
    public boolean disableIceAndSnow;
    public boolean updatePathfindingOnBlockUpdate;
    public boolean tickMarkers;
    public boolean hasLimitedSensors;
    public boolean hasLimitedBehaviors;
    public long fixedChunkInhabitedTime;
    public long autoSaveInterval;
    public int maxAutoSaveChunksPerTick;
    public DespawnRange.Shape cachedDespawnShape;
    public static BlockPos lastPhysicsProblem;
    private int tileTickPosition;
    public final Map<ServerExplosion.CacheKey, Float> explosionDensityCache;
    public Long2ObjectLinkedOpenHashMap<RedstoneTorchBlock.Toggle> redstoneUpdateInfos;
    public boolean inUnloadState;
    public RedstoneWireTurbo turbo;
    private EntityLookup entityLookup;
    private final ConcurrentLong2ReferenceChainedHashTable<ChunkData> chunkData;
    private static final FluidState AIR_FLUIDSTATE;
    private final int minY;
    private final int height;
    private final int maxY;
    public final int minSectionY;
    public final int maxSectionY;
    private final int sectionsCount;
    public LevelLightEngine cachedLightEngine;
    public boolean tickBlockEntities;
    public boolean canHaveWeather;
    public boolean isThundering;
    public boolean isRaining;
    public Difficulty cachedDifficulty;
    private DimensionType cachedDimensionType;
    
    public static ResourceKey<Level> getSpoofWorld() {
        if (Level.SPOOF == null) {
            Level.SPOOF = ResourceKey.create((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION, Identifier.withDefaultNamespace("spoof"));
        }
        return Level.SPOOF;
    }
    
    public WorldConfiguration paperConfig() {
        return this.paperConfig;
    }
    
    public CraftWorld getWorld() {
        return this.world;
    }
    
    public CraftServer getCraftServer() {
        return (CraftServer)Bukkit.getServer();
    }
    
    @Override
    public boolean hasChunk(final int chunkX, final int chunkZ) {
        return this.getChunkIfLoaded(chunkX, chunkZ) != null;
    }
    
    private int getTicksPerSpawn(final SpawnCategory spawnCategory) {
        final int perWorld = this.paperConfig().entities.spawning.ticksPerSpawn.getInt(CraftSpawnCategory.toNMS(spawnCategory));
        if (perWorld >= 0) {
            return perWorld;
        }
        return this.getCraftServer().getTicksPerSpawns(spawnCategory);
    }
    
    public abstract ResourceKey<LevelStem> getTypeKey();
    
    @Override
    public final EntityLookup moonrise$getEntityLookup() {
        return this.entityLookup;
    }
    
    @Override
    public final void moonrise$setEntityLookup(final EntityLookup entityLookup) {
        if (this.entityLookup != null && !(this.entityLookup instanceof DefaultEntityLookup)) {
            throw new IllegalStateException("Entity lookup already initialised");
        }
        this.entityLookup = entityLookup;
    }
    
    @Override
    public final <T extends Entity> SimpleEntityList<T> getEntitiesOfClass(final Class<T> entityClass, final AABB boundingBox, final Predicate<? super T> predicate) {
        final SimpleEntityList<T> ret = new SimpleEntityList<T>();
        this.moonrise$getEntityLookup().getEntities((Class<? extends Entity>)entityClass, (Entity)null, boundingBox, (List<? super Entity>)ret, (Predicate<? super Entity>)predicate);
        return ret;
    }
    
    public final SimpleItemEntityList getItemEntitiesOfClass(final AABB boundingBox, final Predicate<ItemEntity> predicate) {
        final SimpleItemEntityList ret = new SimpleItemEntityList();
        this.moonrise$getEntityLookup().getItemEntities(ItemEntity.class, null, boundingBox, ret, predicate);
        return ret;
    }
    
    public final <T extends Entity> SimpleEntityList<T> getEntitiesOfClass(final Class<T> entityClass, final AABB boundingBox, final Predicate<? super T> predicate, final int maxCount) {
        final SimpleEntityList<T> ret = new SimpleEntityList<T>();
        this.moonrise$getEntityLookup().getEntities((Class<? extends Entity>)entityClass, (Entity)null, boundingBox, (List<? super Entity>)ret, (Predicate<? super Entity>)predicate, maxCount);
        return ret;
    }
    
    @Override
    public final List<Entity> moonrise$getHardCollidingEntities(final Entity entity, final AABB box, final Predicate<? super Entity> predicate) {
        final List<Entity> ret = new SimpleEntityList<Entity>();
        this.moonrise$getEntityLookup().getHardCollidingEntities(entity, box, ret, predicate);
        return ret;
    }
    
    @Override
    public LevelChunk moonrise$getFullChunkIfLoaded(final int chunkX, final int chunkZ) {
        return (LevelChunk)this.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
    }
    
    @Override
    public ChunkAccess moonrise$getAnyChunkIfLoaded(final int chunkX, final int chunkZ) {
        return this.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.EMPTY, false);
    }
    
    @Override
    public ChunkAccess moonrise$getSpecificChunkIfLoaded(final int chunkX, final int chunkZ, final ChunkStatus leastStatus) {
        return this.getChunkSource().getChunk(chunkX, chunkZ, leastStatus, false);
    }
    
    @Override
    public void moonrise$midTickTasks() {
    }
    
    @Override
    public final ChunkData moonrise$getChunkData(final long chunkKey) {
        return this.chunkData.get(chunkKey);
    }
    
    @Override
    public final ChunkData moonrise$getChunkData(final int chunkX, final int chunkZ) {
        return this.chunkData.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
    }
    
    @Override
    public final ChunkData moonrise$requestChunkData(final long chunkKey) {
        return this.chunkData.compute(chunkKey, (ca.spottedleaf.concurrentutil.function.BiLong1Function<? super ChunkData, ? extends ChunkData>)((keyInMap, valueInMap) -> {
            if (valueInMap == null) {
                final ChunkData ret = new ChunkData();
                ret.increaseRef();
                return ret;
            }
            valueInMap.increaseRef();
            return valueInMap;
        }));
    }
    
    @Override
    public final ChunkData moonrise$releaseChunkData(final long chunkKey) {
        return this.chunkData.compute(chunkKey, (ca.spottedleaf.concurrentutil.function.BiLong1Function<? super ChunkData, ? extends ChunkData>)((keyInMap, chunkData) -> (chunkData.decreaseRef() == 0) ? null : chunkData));
    }
    
    @Override
    public boolean moonrise$areChunksLoaded(final int fromX, final int fromZ, final int toX, final int toZ) {
        final ChunkSource chunkSource = this.getChunkSource();
        for (int currZ = fromZ; currZ <= toZ; ++currZ) {
            for (int currX = fromX; currX <= toX; ++currX) {
                if (!chunkSource.hasChunk(currX, currZ)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    @Override
    public boolean hasChunksAt(final int minBlockX, final int minBlockZ, final int maxBlockX, final int maxBlockZ) {
        return this.moonrise$areChunksLoaded(minBlockX >> 4, minBlockZ >> 4, maxBlockX >> 4, maxBlockZ >> 4);
    }
    
    @Override
    public ChunkAccess getChunk(final int x, final int z, final ChunkStatus status) {
        return this.getChunk(x, z, status, true);
    }
    
    @Override
    public BlockPos getHeightmapPos(final Heightmap.Types types, final BlockPos blockPos) {
        return new BlockPos(blockPos.getX(), this.getHeight(types, blockPos.getX(), blockPos.getZ()), blockPos.getZ());
    }
    
    @Override
    public boolean isUnobstructed(final Entity entity) {
        final AABB boundingBox = entity.getBoundingBox();
        if (CollisionUtil.isEmpty(boundingBox)) {
            return true;
        }
        final List<Entity> entities = this.getEntities(entity, boundingBox.inflate(-1.0E-7, -1.0E-7, -1.0E-7), null);
        for (int i = 0, len = entities.size(); i < len; ++i) {
            final Entity otherEntity = entities.get(i);
            if (!otherEntity.isSpectator() && !otherEntity.isRemoved() && otherEntity.blocksBuilding && !otherEntity.isPassengerOfSameVehicle(entity)) {
                return false;
            }
        }
        return true;
    }
    
    private static BlockHitResult miss(final ClipContext clipContext) {
        final Vec3 to = clipContext.getTo();
        final Vec3 from = clipContext.getFrom();
        return BlockHitResult.miss(to, Direction.getApproximateNearest(from.x - to.x, from.y - to.y, from.z - to.z), BlockPos.containing(to.x, to.y, to.z));
    }
    
    private static BlockHitResult fastClip(final Vec3 from, final Vec3 to, final Level level, final ClipContext clipContext) {
        final double adjX = 1.0E-7 * (from.x - to.x);
        final double adjY = 1.0E-7 * (from.y - to.y);
        final double adjZ = 1.0E-7 * (from.z - to.z);
        if (adjX == 0.0 && adjY == 0.0 && adjZ == 0.0) {
            return miss(clipContext);
        }
        final double toXAdj = to.x - adjX;
        final double toYAdj = to.y - adjY;
        final double toZAdj = to.z - adjZ;
        final double fromXAdj = from.x + adjX;
        final double fromYAdj = from.y + adjY;
        final double fromZAdj = from.z + adjZ;
        int currX = Mth.floor(fromXAdj);
        int currY = Mth.floor(fromYAdj);
        int currZ = Mth.floor(fromZAdj);
        final BlockPos.MutableBlockPos currPos = new BlockPos.MutableBlockPos();
        final double diffX = toXAdj - fromXAdj;
        final double diffY = toYAdj - fromYAdj;
        final double diffZ = toZAdj - fromZAdj;
        final double dxDouble = Math.signum(diffX);
        final double dyDouble = Math.signum(diffY);
        final double dzDouble = Math.signum(diffZ);
        final int dx = (int)dxDouble;
        final int dy = (int)dyDouble;
        final int dz = (int)dzDouble;
        final double normalizedDiffX = (diffX == 0.0) ? Double.MAX_VALUE : (dxDouble / diffX);
        final double normalizedDiffY = (diffY == 0.0) ? Double.MAX_VALUE : (dyDouble / diffY);
        final double normalizedDiffZ = (diffZ == 0.0) ? Double.MAX_VALUE : (dzDouble / diffZ);
        double normalizedCurrX = normalizedDiffX * ((diffX > 0.0) ? (1.0 - Mth.frac(fromXAdj)) : Mth.frac(fromXAdj));
        double normalizedCurrY = normalizedDiffY * ((diffY > 0.0) ? (1.0 - Mth.frac(fromYAdj)) : Mth.frac(fromYAdj));
        double normalizedCurrZ = normalizedDiffZ * ((diffZ > 0.0) ? (1.0 - Mth.frac(fromZAdj)) : Mth.frac(fromZAdj));
        LevelChunkSection[] lastChunk = null;
        PalettedContainer<BlockState> lastSection = null;
        int lastChunkX = Integer.MIN_VALUE;
        int lastChunkY = Integer.MIN_VALUE;
        int lastChunkZ = Integer.MIN_VALUE;
        final int minSection = WorldUtil.getMinSection(level);
        while (true) {
            currPos.set(currX, currY, currZ);
            final int newChunkX = currX >> 4;
            final int newChunkY = currY >> 4;
            final int newChunkZ = currZ >> 4;
            final int chunkDiff = (newChunkX ^ lastChunkX) | (newChunkZ ^ lastChunkZ);
            final int chunkYDiff = newChunkY ^ lastChunkY;
            if ((chunkDiff | chunkYDiff) != 0x0) {
                if (chunkDiff != 0) {
                    lastChunk = level.getChunk(newChunkX, newChunkZ).getSections();
                }
                final int sectionY = newChunkY - minSection;
                lastSection = ((sectionY >= 0 && sectionY < lastChunk.length) ? lastChunk[sectionY].states : null);
                lastChunkX = newChunkX;
                lastChunkY = newChunkY;
                lastChunkZ = newChunkZ;
            }
            final BlockState blockState;
            if (lastSection != null && !(blockState = lastSection.get((currX & 0xF) | (currZ & 0xF) << 4 | (currY & 0xF) << 8)).isAir()) {
                final VoxelShape blockCollision = clipContext.getBlockShape(blockState, level, currPos);
                final BlockHitResult blockHit = blockCollision.isEmpty() ? null : level.clipWithInteractionOverride(from, to, currPos, blockCollision, blockState);
                final FluidState fluidState;
                if (clipContext.fluid != ClipContext.Fluid.NONE && (fluidState = blockState.getFluidState()) != Level.AIR_FLUIDSTATE) {
                    final VoxelShape fluidCollision = clipContext.getFluidShape(fluidState, level, currPos);
                    final BlockHitResult fluidHit = fluidCollision.clip(from, to, currPos);
                    if (fluidHit != null) {
                        if (blockHit == null) {
                            return fluidHit;
                        }
                        return (from.distanceToSqr(blockHit.getLocation()) <= from.distanceToSqr(fluidHit.getLocation())) ? blockHit : fluidHit;
                    }
                }
                if (blockHit != null) {
                    return blockHit;
                }
            }
            if (normalizedCurrX > 1.0 && normalizedCurrY > 1.0 && normalizedCurrZ > 1.0) {
                return miss(clipContext);
            }
            if (normalizedCurrX < normalizedCurrY) {
                if (normalizedCurrX < normalizedCurrZ) {
                    currX += dx;
                    normalizedCurrX += normalizedDiffX;
                }
                else {
                    currZ += dz;
                    normalizedCurrZ += normalizedDiffZ;
                }
            }
            else if (normalizedCurrY < normalizedCurrZ) {
                currY += dy;
                normalizedCurrY += normalizedDiffY;
            }
            else {
                currZ += dz;
                normalizedCurrZ += normalizedDiffZ;
            }
        }
    }
    
    @Override
    public BlockHitResult clip(final ClipContext clipContext) {
        return fastClip(clipContext.getFrom(), clipContext.getTo(), this, clipContext);
    }
    
    @Override
    public boolean collidesWithSuffocatingBlock(final Entity entity, final AABB box) {
        return CollisionUtil.getCollisionsForBlocksOrWorldBorder(this, entity, box, null, null, 8, (state, pos) -> state.isSuffocating(this, pos));
    }
    
    private static VoxelShape inflateAABBToVoxel(final AABB aabb, final double x, final double y, final double z) {
        return Shapes.create(aabb.minX - x, aabb.minY - y, aabb.minZ - z, aabb.maxX + x, aabb.maxY + y, aabb.maxZ + z);
    }
    
    @Override
    public Optional<Vec3> findFreePosition(final Entity entity, final VoxelShape boundsShape, final Vec3 fromPosition, final double rangeX, final double rangeY, final double rangeZ) {
        if (boundsShape.isEmpty()) {
            return Optional.empty();
        }
        final double expandByX = rangeX * 0.5;
        final double expandByY = rangeY * 0.5;
        final double expandByZ = rangeZ * 0.5;
        final AABB collectionVolume = boundsShape.bounds().inflate(expandByX, expandByY, expandByZ);
        final List<AABB> aabbs = new ArrayList<AABB>();
        final List<VoxelShape> voxels = new ArrayList<VoxelShape>();
        CollisionUtil.getCollisionsForBlocksOrWorldBorder(this, entity, collectionVolume, voxels, aabbs, 4, null);
        final WorldBorder worldBorder = this.getWorldBorder();
        if (worldBorder != null) {
            aabbs.removeIf(aabb -> !worldBorder.isWithinBounds(aabb));
            voxels.removeIf(shape -> !worldBorder.isWithinBounds(shape.bounds()));
        }
        for (int i = 0, len = voxels.size(); i < len; ++i) {
            aabbs.addAll(voxels.get(i).toAabbs());
        }
        final VoxelShape first = aabbs.isEmpty() ? Shapes.empty() : inflateAABBToVoxel(aabbs.get(0), expandByX, expandByY, expandByZ);
        final VoxelShape[] rest = new VoxelShape[Math.max(0, aabbs.size() - 1)];
        for (int j = 1, len2 = aabbs.size(); j < len2; ++j) {
            rest[j - 1] = inflateAABBToVoxel(aabbs.get(j), expandByX, expandByY, expandByZ);
        }
        final VoxelShape joined = Shapes.or(first, rest);
        final VoxelShape freeSpace = Shapes.joinUnoptimized(boundsShape, joined, BooleanOp.ONLY_FIRST);
        return freeSpace.closestPointTo(fromPosition);
    }
    
    @Override
    public Optional<BlockPos> findSupportingBlock(final Entity entity, final AABB aabb) {
        final int minSection = WorldUtil.getMinSection(this);
        final int minBlockX = Mth.floor(aabb.minX - 1.0E-7) - 1;
        final int maxBlockX = Mth.floor(aabb.maxX + 1.0E-7) + 1;
        final int minBlockY = Math.max((minSection << 4) - 1, Mth.floor(aabb.minY - 1.0E-7) - 1);
        final int maxBlockY = Math.min((WorldUtil.getMaxSection(this) << 4) + 16, Mth.floor(aabb.maxY + 1.0E-7) + 1);
        final int minBlockZ = Mth.floor(aabb.minZ - 1.0E-7) - 1;
        final int maxBlockZ = Mth.floor(aabb.maxZ + 1.0E-7) + 1;
        final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        final CollisionUtil.LazyEntityCollisionContext collisionShape = new CollisionUtil.LazyEntityCollisionContext(entity);
        BlockPos selected = null;
        double selectedDistance = Double.MAX_VALUE;
        final Vec3 entityPos = entity.position();
        if (minBlockY > maxBlockY) {
            return Optional.empty();
        }
        final int minChunkX = minBlockX >> 4;
        final int maxChunkX = maxBlockX >> 4;
        final int minChunkY = minBlockY >> 4;
        final int maxChunkY = maxBlockY >> 4;
        final int minChunkZ = minBlockZ >> 4;
        final int maxChunkZ = maxBlockZ >> 4;
        final ChunkSource chunkSource = this.getChunkSource();
        for (int currChunkZ = minChunkZ; currChunkZ <= maxChunkZ; ++currChunkZ) {
            for (int currChunkX = minChunkX; currChunkX <= maxChunkX; ++currChunkX) {
                final ChunkAccess chunk = chunkSource.getChunk(currChunkX, currChunkZ, ChunkStatus.FULL, false);
                if (chunk != null) {
                    final LevelChunkSection[] sections = chunk.getSections();
                    for (int currChunkY = minChunkY; currChunkY <= maxChunkY; ++currChunkY) {
                        final int sectionIdx = currChunkY - minSection;
                        if (sectionIdx >= 0) {
                            if (sectionIdx < sections.length) {
                                final LevelChunkSection section = sections[sectionIdx];
                                if (!section.hasOnlyAir()) {
                                    final boolean hasSpecial = section.moonrise$hasSpecialCollidingBlocks();
                                    final int sectionAdjust = hasSpecial ? 0 : 1;
                                    final PalettedContainer<BlockState> blocks = section.states;
                                    final int minXIterate = (currChunkX == minChunkX) ? ((minBlockX & 0xF) + sectionAdjust) : 0;
                                    final int maxXIterate = (currChunkX == maxChunkX) ? ((maxBlockX & 0xF) - sectionAdjust) : 15;
                                    final int minZIterate = (currChunkZ == minChunkZ) ? ((minBlockZ & 0xF) + sectionAdjust) : 0;
                                    final int maxZIterate = (currChunkZ == maxChunkZ) ? ((maxBlockZ & 0xF) - sectionAdjust) : 15;
                                    final int minYIterate = (currChunkY == minChunkY) ? ((minBlockY & 0xF) + sectionAdjust) : 0;
                                    for (int maxYIterate = (currChunkY == maxChunkY) ? ((maxBlockY & 0xF) - sectionAdjust) : 15, currY = minYIterate; currY <= maxYIterate; ++currY) {
                                        final int blockY = currY | currChunkY << 4;
                                        mutablePos.setY(blockY);
                                        for (int currZ = minZIterate; currZ <= maxZIterate; ++currZ) {
                                            final int blockZ = currZ | currChunkZ << 4;
                                            mutablePos.setZ(blockZ);
                                            for (int currX = minXIterate; currX <= maxXIterate; ++currX) {
                                                final int localBlockIndex = currX | currZ << 4 | currY << 8;
                                                final int blockX = currX | currChunkX << 4;
                                                mutablePos.setX(blockX);
                                                final int edgeCount = hasSpecial ? ((blockX == minBlockX || blockX == maxBlockX) + (blockY == minBlockY || blockY == maxBlockY) + (blockZ == minBlockZ || blockZ == maxBlockZ)) : 0;
                                                if (edgeCount != 3) {
                                                    final double distance = mutablePos.distToCenterSqr(entityPos);
                                                    if (distance <= selectedDistance) {
                                                        if (distance != selectedDistance || selected.compareTo((Vec3i)mutablePos) < 0) {
                                                            final BlockState blockData = blocks.get(localBlockIndex);
                                                            if (!blockData.moonrise$emptyContextCollisionShape()) {
                                                                VoxelShape blockCollision = blockData.moonrise$getConstantContextCollisionShape();
                                                                if (edgeCount == 0 || ((edgeCount != 1 || blockData.hasLargeCollisionShape()) && (edgeCount != 2 || blockData.getBlock() == Blocks.MOVING_PISTON))) {
                                                                    if (blockCollision == null) {
                                                                        blockCollision = blockData.getCollisionShape(this, mutablePos, collisionShape);
                                                                        if (blockCollision.isEmpty()) {
                                                                            continue;
                                                                        }
                                                                    }
                                                                    final AABB shiftedAABB = aabb.move(-blockX, -blockY, -blockZ);
                                                                    final AABB singleAABB = blockCollision.moonrise$getSingleAABBRepresentation();
                                                                    if (singleAABB != null) {
                                                                        if (CollisionUtil.voxelShapeIntersect(singleAABB, shiftedAABB)) {
                                                                            selected = mutablePos.immutable();
                                                                            selectedDistance = distance;
                                                                        }
                                                                    }
                                                                    else if (CollisionUtil.voxelShapeIntersectNoEmpty(blockCollision, shiftedAABB)) {
                                                                        selected = mutablePos.immutable();
                                                                        selectedDistance = distance;
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return Optional.ofNullable(selected);
    }
    
    @Override
    public int getMinY() {
        return this.minY;
    }
    
    @Override
    public int getHeight() {
        return this.height;
    }
    
    @Override
    public int getMaxY() {
        return this.maxY;
    }
    
    @Override
    public int getSectionsCount() {
        return this.sectionsCount;
    }
    
    @Override
    public int getMinSectionY() {
        return this.minSectionY;
    }
    
    @Override
    public int getMaxSectionY() {
        return this.maxSectionY;
    }
    
    @Override
    public boolean isInsideBuildHeight(final int blockY) {
        return blockY >= this.minY && blockY <= this.maxY;
    }
    
    @Override
    public boolean isOutsideBuildHeight(final BlockPos pos) {
        return this.isOutsideBuildHeight(pos.getY());
    }
    
    @Override
    public boolean isOutsideBuildHeight(final int blockY) {
        return blockY < this.minY || blockY > this.maxY;
    }
    
    @Override
    public int getSectionIndex(final int blockY) {
        return (blockY >> 4) - this.minSectionY;
    }
    
    @Override
    public int getSectionIndexFromSectionY(final int sectionY) {
        return sectionY - this.minSectionY;
    }
    
    @Override
    public int getSectionYFromSectionIndex(final int sectionIdx) {
        return sectionIdx + this.minSectionY;
    }
    
    @Override
    public abstract Holder<Biome> getUncachedNoiseBiome(final int p0, final int p1, final int p2);
    
    @Override
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z) {
        final ChunkAccess chunk = this.getChunk(x >> 2, z >> 2, ChunkStatus.BIOMES, false);
        return (chunk != null) ? chunk.getNoiseBiome(x, y, z) : this.getUncachedNoiseBiome(x, y, z);
    }
    
    protected Level(final WritableLevelData levelData, final ResourceKey<Level> dimension, final RegistryAccess registryAccess, final Holder<DimensionType> dimensionTypeRegistration, final boolean isClientSide, final boolean isDebug, final long biomeZoomSeed, final int maxChainedNeighborUpdates, final ChunkGenerator generator, final BiomeProvider biomeProvider, final World.Environment environment, final Function<SpigotWorldConfig, WorldConfiguration> paperWorldConfigCreator, final Executor executor) {
        this(levelData, dimension, registryAccess, dimensionTypeRegistration, isClientSide, isDebug, biomeZoomSeed, maxChainedNeighborUpdates, generator, biomeProvider, environment, paperWorldConfigCreator, null, executor);
    }
    
    protected Level(final WritableLevelData levelData, final ResourceKey<Level> dimension, final RegistryAccess registryAccess, final Holder<DimensionType> dimensionTypeRegistration, final boolean isClientSide, final boolean isDebug, final long biomeZoomSeed, final int maxChainedNeighborUpdates, final ChunkGenerator generator, final BiomeProvider biomeProvider, final World.Environment environment, final Function<SpigotWorldConfig, WorldConfiguration> paperWorldConfigCreator, final WorldConfigsCache.Entry configCache, final Executor executor) {
        this.blockEntityTickers = new BlockEntityTickersList();
        this.pendingBlockEntityTickers = (List<TickingBlockEntity>)Lists.newArrayList();
        this.randValue = RandomSource.create().nextInt();
        this.random = new ThreadUnsafeRandom(RandomSupport.generateUniqueSeed());
        this.threadSafeRandom = RandomSource.createThreadSafe();
        this.natureSpawnChunkMap = new TickableChunksMap();
        this.despawnMap = new DespawnMap();
        this.captureBlockStates = false;
        this.captureTreeGeneration = false;
        this.capturedBlockStates = new Object2ObjectLinkedOpenHashMap<BlockPos, CraftBlockState>();
        this.capturedTileEntities = new Object2ObjectLinkedOpenHashMap<BlockPos, BlockEntity>();
        this.ticksPerSpawnCategory = new long[SpawnCategory.values().length];
        this.explosionDensityCache = new HashMap<ServerExplosion.CacheKey, Float>();
        this.inUnloadState = false;
        this.turbo = (UniverseConfig.enableParallelWorldTicking ? new RedstoneWireTurbo((RedStoneWireBlock)Blocks.REDSTONE_WIRE) : null);
        this.chunkData = new ConcurrentLong2ReferenceChainedHashTable<ChunkData>();
        this.tickBlockEntities = true;
        this.simpleRandom = new SimpleThreadUnsafeRandom(RandomSupport.generateUniqueSeed());
        final DimensionType dimType = dimensionTypeRegistration.value();
        this.cachedDimensionType = dimType;
        this.cachedDifficulty = levelData.getDifficulty();
        this.hasSkyLight = dimType.hasSkyLight();
        this.minY = dimType.minY();
        this.height = dimType.height();
        this.maxY = this.minY + this.height - 1;
        this.minSectionY = this.minY >> 4;
        this.maxSectionY = this.maxY >> 4;
        this.sectionsCount = this.maxSectionY - this.minSectionY + 1;
        if (configCache != null) {
            this.spigotConfig = configCache.spigot();
            this.paperConfig = configCache.paper();
            this.purpurConfig = configCache.purpur();
        }
        else {
            this.spigotConfig = new SpigotWorldConfig(((PrimaryLevelData)levelData).getLevelName());
            this.paperConfig = paperWorldConfigCreator.apply(this.spigotConfig);
            this.purpurConfig = new PurpurWorldConfig(((PrimaryLevelData)levelData).getLevelName());
        }
        this.paperConfig.updateConfigs(this);
        this.generator = generator;
        this.world = new CraftWorld((ServerLevel)this, generator, biomeProvider, environment);
        this.cachedDespawnShape = this.paperConfig.entities.spawning.despawnRangeShape;
        for (final SpawnCategory spawnCategory : SpawnCategory.values()) {
            if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                this.ticksPerSpawnCategory[spawnCategory.ordinal()] = this.getTicksPerSpawn(spawnCategory);
            }
        }
        this.levelData = levelData;
        this.dimensionTypeRegistration = dimensionTypeRegistration;
        this.dimension = dimension;
        this.isSpoofDimension = (Level.SPOOF != null && dimension == Level.SPOOF);
        this.isClientSide = isClientSide;
        this.thread = Thread.currentThread();
        this.biomeManager = new BiomeManager(this, biomeZoomSeed);
        this.isDebug = isDebug;
        this.neighborUpdater = new CollectingNeighborUpdater(this, maxChainedNeighborUpdates);
        this.registryAccess = registryAccess;
        this.palettedContainerFactory = PalettedContainerFactory.create(registryAccess);
        this.damageSources = new DamageSources(registryAccess);
        this.entityLookup = new DefaultEntityLookup(this);
        this.chunkPacketBlockController = (this.paperConfig().anticheat.antiXray.enabled ? new ChunkPacketBlockControllerAntiXray(this, executor) : ChunkPacketBlockController.NO_OPERATION_INSTANCE);
        this.canHaveWeather = this.canHaveWeather();
    }
    
    public final boolean checkEntityCollision(final BlockState state, final Entity source, final CollisionContext collisionContext, final BlockPos position, final boolean checkCanSee) {
        VoxelShape collisionShape = state.getCollisionShape(this, position, collisionContext);
        if (collisionShape.isEmpty()) {
            return true;
        }
        collisionShape = collisionShape.move(position.getX(), position.getY(), position.getZ());
        if (collisionShape.isEmpty()) {
            return true;
        }
        final List<Entity> entities = this.getEntities(null, collisionShape.bounds());
        for (int i = 0, len = entities.size(); i < len; ++i) {
            final Entity entity = entities.get(i);
            if (!checkCanSee || !(source instanceof ServerPlayer) || !(entity instanceof ServerPlayer) || ((ServerPlayer)source).getBukkitEntity().canSee(((ServerPlayer)entity).getBukkitEntity())) {
                if (!entity.isRemoved()) {
                    if (entity.blocksBuilding) {
                        if (Shapes.joinIsNotEmpty(collisionShape, Shapes.create(entity.getBoundingBox()), BooleanOp.AND)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }
    
    @Override
    public boolean isClientSide() {
        return this.isClientSide;
    }
    
    @Override
    public MinecraftServer getServer() {
        return null;
    }
    
    public HitResult.Type clipDirect(final Vec3 start, final Vec3 end, final CollisionContext context) {
        return this.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, context)).getType();
    }
    
    public boolean isInWorldBounds(final BlockPos pos) {
        return pos.isInsideBuildHeightAndWorldBoundsHorizontal(this);
    }
    
    public boolean isInValidBounds(final BlockPos blockPos) {
        return !this.isOutsideBuildHeight(blockPos) && isInValidBoundsHorizontal(blockPos);
    }
    
    public static boolean isInSpawnableBounds(final BlockPos pos) {
        return !isOutsideSpawnableHeight(pos.getY()) && isInWorldBoundsHorizontal(pos);
    }
    
    private static boolean isInWorldBoundsHorizontal(final BlockPos pos) {
        return pos.getX() >= -30000000 && pos.getZ() >= -30000000 && pos.getX() < 30000000 && pos.getZ() < 30000000;
    }
    
    private static boolean isInValidBoundsHorizontal(final BlockPos blockPos) {
        final int sectionPosX = SectionPos.blockToSectionCoord(blockPos.getX());
        final int sectionPosZ = SectionPos.blockToSectionCoord(blockPos.getZ());
        return ChunkPos.isValid(sectionPosX, sectionPosZ);
    }
    
    private static boolean isOutsideSpawnableHeight(final int y) {
        return y < -20000000 || y >= 20000000;
    }
    
    public final LevelChunk getChunkAt(final BlockPos pos) {
        return this.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }
    
    @Override
    public final LevelChunk getChunk(final int chunkX, final int chunkZ) {
        final ServerChunkCache cps = ((ServerLevel)this).getChunkSource();
        final LevelChunk ifLoaded = cps.getChunkAtIfLoadedImmediately(chunkX, chunkZ);
        if (ifLoaded != null) {
            return ifLoaded;
        }
        return (LevelChunk)cps.getChunk(chunkX, chunkZ, ChunkStatus.FULL, true);
    }
    
    @Override
    public final ChunkAccess getChunkIfLoadedImmediately(final int x, final int z) {
        return ((ServerLevel)this).chunkSource.getChunkAtIfLoadedImmediately(x, z);
    }
    
    @Override
    public final BlockState getBlockStateIfLoaded(final BlockPos pos) {
        if (this.captureTreeGeneration) {
            final CraftBlockState previous = this.capturedBlockStates.get(pos);
            if (previous != null) {
                return previous.getHandle();
            }
        }
        final int y = pos.getY();
        if (y < this.minY || y > this.maxY) {
            return Blocks.VOID_AIR.defaultBlockState();
        }
        final ChunkAccess chunk = this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
        return (chunk == null) ? null : chunk.getBlockState(pos);
    }
    
    @Override
    public final FluidState getFluidIfLoaded(final BlockPos pos) {
        final ChunkAccess chunk = this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
        return (chunk == null) ? null : chunk.getFluidState(pos);
    }
    
    @Override
    public final boolean hasChunkAt(final BlockPos pos) {
        return this.getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }
    
    public final boolean isLoadedAndInBounds(final BlockPos pos) {
        return this.getWorldBorder().isWithinBounds(pos) && this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }
    
    public LevelChunk getChunkIfLoaded(final int x, final int z) {
        return ((ServerLevel)this).getChunkSource().getChunkAtIfLoadedImmediately(x, z);
    }
    
    public final LevelChunk getChunkIfLoaded(final BlockPos pos) {
        return ((ServerLevel)this).getChunkSource().getChunkAtIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
    }
    
    public final BlockState getBlockStateIfLoadedAndInBounds(final BlockPos pos) {
        return this.getWorldBorder().isWithinBounds(pos) ? this.getBlockStateIfLoaded(pos) : null;
    }
    
    @Override
    public ChunkAccess getChunk(final int x, final int z, final ChunkStatus chunkStatus, final boolean requireChunk) {
        final ChunkAccess chunk = this.getChunkSource().getChunk(x, z, chunkStatus, requireChunk);
        if (chunk == null && requireChunk) {
            throw new IllegalStateException("Should always be able to create a chunk!");
        }
        return chunk;
    }
    
    @Override
    public boolean setBlock(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags) {
        return this.setBlock(pos, state, flags, 512);
    }
    
    @Override
    public boolean setBlock(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags, final int recursionLeft) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(this, pos, "Updating block asynchronously");
        }
        if (this.captureTreeGeneration) {
            final BlockState type = this.getBlockState(pos);
            if (!type.isDestroyable()) {
                return false;
            }
            CraftBlockState blockstate = this.capturedBlockStates.get(pos);
            if (blockstate == null) {
                blockstate = CapturedBlockState.getTreeBlockState(this, pos, flags);
                this.capturedBlockStates.put(pos.immutable(), blockstate);
            }
            blockstate.setData(state);
            blockstate.setFlags(flags);
            return true;
        }
        else {
            final int y = pos.getY();
            if (y < this.minY || y > this.maxY) {
                return false;
            }
            if (!this.isClientSide() && this.isDebug()) {
                return false;
            }
            final LevelChunk chunkAt = this.getChunkAt(pos);
            final Block block = state.getBlock();
            boolean captured = false;
            if (this.captureBlockStates) {
                CraftBlockState snapshot;
                if (!this.capturedBlockStates.containsKey(pos)) {
                    snapshot = (CraftBlockState)CraftBlock.at(this, pos).getState();
                    this.capturedBlockStates.put(pos.immutable(), snapshot);
                    captured = true;
                }
                else {
                    snapshot = this.capturedBlockStates.get(pos);
                }
                snapshot.setFlags(flags);
            }
            final BlockState blockState = chunkAt.setBlockState(pos, state, flags);
            this.chunkPacketBlockController.onBlockChange(this, pos, state, blockState, flags, recursionLeft);
            if (blockState == null) {
                if (this.captureBlockStates && captured) {
                    this.capturedBlockStates.remove(pos);
                }
                return false;
            }
            final BlockState blockState2 = this.getBlockState(pos);
            if (!this.captureBlockStates) {
                try {
                    this.notifyAndUpdatePhysics(pos, chunkAt, blockState, state, blockState2, flags, recursionLeft);
                }
                catch (final StackOverflowError ex) {
                    Level.lastPhysicsProblem = pos.immutable();
                }
            }
            return true;
        }
    }
    
    public void notifyAndUpdatePhysics(final BlockPos pos, final LevelChunk chunkAt, final BlockState oldState, final BlockState newState, final BlockState currentState, @Block.UpdateFlags final int flags, final int recursionLeft) {
        final BlockState state = newState;
        final BlockState blockState = oldState;
        final BlockState blockState2 = currentState;
        if (blockState2 == state) {
            if (blockState != blockState2) {
                this.setBlocksDirty(pos, blockState, blockState2);
            }
            if ((flags & 0x2) != 0x0 && (!this.isClientSide() || (flags & 0x4) == 0x0) && (this.isClientSide() || chunkAt == null || (chunkAt.getFullStatus() != null && chunkAt.getFullStatus().isOrAfterFull))) {
                this.sendBlockUpdated(pos, blockState, state, flags);
            }
            if ((flags & 0x1) != 0x0) {
                this.updateNeighborsAt(pos, blockState.getBlock());
                if (!this.isClientSide() && state.hasAnalogOutputSignal()) {
                    this.updateNeighbourForOutputSignal(pos, newState.getBlock());
                }
            }
            if ((flags & 0x10) == 0x0 && recursionLeft > 0) {
                final int i = flags & 0xFFFFFFDE;
                blockState.updateIndirectNeighbourShapes(this, pos, i, recursionLeft - 1);
                boolean cancelledUpdates = false;
                if (((ServerLevel)this).hasPhysicsEvent) {
                    final BlockPhysicsEvent event = new BlockPhysicsEvent(CraftBlock.at(this, pos), CraftBlockData.fromData(state));
                    cancelledUpdates = !event.callEvent();
                }
                if (!cancelledUpdates) {
                    state.updateNeighbourShapes(this, pos, i, recursionLeft - 1);
                    state.updateIndirectNeighbourShapes(this, pos, i, recursionLeft - 1);
                }
            }
            this.updatePOIOnBlockStateChange(pos, blockState, blockState2);
        }
    }
    
    public void updatePOIOnBlockStateChange(final BlockPos pos, final BlockState oldState, final BlockState newState) {
    }
    
    @Override
    public boolean removeBlock(final BlockPos pos, final boolean movedByPiston) {
        final FluidState fluidState = this.getFluidState(pos);
        return this.setBlock(pos, fluidState.createLegacyBlock(), 0x3 | (movedByPiston ? 64 : 0));
    }
    
    @Override
    public boolean destroyBlock(final BlockPos pos, boolean dropBlock, final Entity entity, final int recursionLeft) {
        final BlockState blockState = this.getBlockState(pos);
        if (blockState.isAir()) {
            return false;
        }
        final FluidState fluidState = blockState.getFluidState();
        boolean playEffect = true;
        BlockState effectType = blockState;
        int xp = blockState.getBlock().getExpDrop(blockState, (ServerLevel)this, pos, ItemStack.EMPTY, true);
        if (BlockDestroyEvent.getHandlerList().getRegisteredListeners().length > 0) {
            final BlockDestroyEvent event = new BlockDestroyEvent(CraftBlock.at(this, pos), fluidState.createLegacyBlock().createCraftBlockData(), effectType.createCraftBlockData(), xp, dropBlock);
            if (!event.callEvent()) {
                return false;
            }
            effectType = ((CraftBlockData)event.getEffectBlock()).getState();
            playEffect = event.playEffect();
            dropBlock = event.willDrop();
            xp = event.getExpToDrop();
        }
        if (playEffect && !(blockState.getBlock() instanceof BaseFireBlock)) {
            this.levelEvent(2001, pos, Block.getId(effectType));
        }
        if (dropBlock) {
            final BlockEntity blockEntity = blockState.hasBlockEntity() ? this.getBlockEntity(pos) : null;
            Block.dropResources(blockState, this, pos, blockEntity, entity, ItemStack.EMPTY, false);
            blockState.getBlock().popExperience((ServerLevel)this, pos, xp, entity);
        }
        final boolean flag = this.setBlock(pos, fluidState.createLegacyBlock(), 3, recursionLeft);
        if (flag) {
            this.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(entity, blockState));
        }
        return flag;
    }
    
    public void addDestroyBlockEffect(final BlockPos pos, final BlockState state) {
    }
    
    public boolean setBlockAndUpdate(final BlockPos pos, final BlockState state) {
        return this.setBlock(pos, state, 3);
    }
    
    public abstract void sendBlockUpdated(final BlockPos p0, final BlockState p1, final BlockState p2, @Block.UpdateFlags final int p3);
    
    public void setBlocksDirty(final BlockPos pos, final BlockState oldState, final BlockState newState) {
    }
    
    public void updateNeighborsAt(final BlockPos pos, final Block block, final Orientation orientation) {
    }
    
    public void updateNeighborsAtExceptFromFacing(final BlockPos pos, final Block block, final Direction facing, final Orientation orientation) {
    }
    
    public void neighborChanged(final BlockPos pos, final Block block, final Orientation orientation) {
    }
    
    public void neighborChanged(final BlockState state, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
    }
    
    @Override
    public void neighborShapeChanged(final Direction direction, final BlockPos pos, final BlockPos neighborPos, final BlockState neighborState, @Block.UpdateFlags final int flags, final int recursionLeft) {
        this.neighborUpdater.shapeUpdate(direction, neighborState, pos, neighborPos, flags, recursionLeft);
    }
    
    public boolean hasNearbyAlivePlayerThatAffectsSpawningForSpawner(final double x, final double y, final double z, final double range) {
        if (range > 33.0) {
            return this.hasNearbyAlivePlayerThatAffectsSpawningForLargerRangeSpawner(x, y, z, range);
        }
        final ReferenceList<ServerPlayer> players = ((ChunkSystemServerLevel)this).moonrise$getNearbyPlayers().getPlayers(new BlockPos.MutableBlockPos(x, y, z), NearbyPlayers.NearbyMapType.GENERAL);
        if (players == null) {
            return false;
        }
        final double distance = (range < 0.0) ? Double.MAX_VALUE : (range * range);
        final ServerPlayer[] raw = players.getRawDataUnchecked();
        for (int len = players.size(), i = 0; i < len; ++i) {
            final ServerPlayer player = raw[i];
            if (!player.isSpectator()) {
                if (player.affectsSpawning) {
                    if (player.distanceToSqr(x, y, z) < distance && player.isAlive()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    public boolean hasNearbyAlivePlayerThatAffectsSpawningForLargerRangeSpawner(final double x, final double y, final double z, final double range) {
        final List<? extends net.minecraft.world.entity.player.Player> players = this.players();
        final double distance = (range < 0.0) ? Double.MAX_VALUE : (range * range);
        for (int itr = 0, len = players.size(); itr < len; ++itr) {
            final net.minecraft.world.entity.player.Player player = (net.minecraft.world.entity.player.Player)players.get(itr);
            if (!player.isSpectator()) {
                if (player.affectsSpawning) {
                    if (player.distanceToSqr(x, y, z) < distance && player.isAlive()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    public boolean hasNearbyAlivePlayerThatAffectsSpawningForZombie(final int x, final int y, final int z, final double range) {
        final ReferenceList<ServerPlayer> players = ((ChunkSystemServerLevel)this).moonrise$getNearbyPlayers().getPlayers(new BlockPos.MutableBlockPos(x, y, z), NearbyPlayers.NearbyMapType.SPAWN_RANGE);
        if (players == null) {
            return false;
        }
        final double distance = (range < 0.0) ? Double.MAX_VALUE : (range * range);
        final ServerPlayer[] raw = players.getRawDataUnchecked();
        for (int len = players.size(), i = 0; i < len; ++i) {
            final ServerPlayer player = raw[i];
            if (!player.isSpectator()) {
                if (player.affectsSpawning) {
                    if (player.distanceToSqr(x, y, z) < distance && player.isAlive()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    @Override
    public int getHeight(final Heightmap.Types heightmapType, final int x, final int z) {
        int i;
        if (x >= -30000000 && z >= -30000000 && x < 30000000 && z < 30000000) {
            final LevelChunk chunk = this.getChunkIfLoaded(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z));
            if (chunk != null) {
                i = chunk.getHeight(heightmapType, x & 0xF, z & 0xF) + 1;
            }
            else {
                i = this.getMinY();
            }
        }
        else {
            i = this.getSeaLevel() + 1;
        }
        return i;
    }
    
    @Override
    public LevelLightEngine getLightEngine() {
        return this.cachedLightEngine;
    }
    
    public int getRawBrightness(final ChunkAccess chunkAccess, final BlockPos pos) {
        return (pos.getX() >= -30000000 && pos.getZ() >= -30000000 && pos.getX() < 30000000 && pos.getZ() < 30000000) ? this.getLightEngine().starlight$getLightEngine().getRawBrightness(pos, chunkAccess, this.getSkyDarken()) : 15;
    }
    
    @Override
    public int getBrightness(final LightLayer lightType, final BlockPos blockPos) {
        return this.cachedLightEngine.getLayerListener(lightType).getLightValue(blockPos);
    }
    
    @Override
    public BlockState getBlockState(final BlockPos pos) {
        if (this.captureTreeGeneration) {
            final CraftBlockState previous = this.capturedBlockStates.get(pos);
            if (previous != null) {
                return previous.getHandle();
            }
        }
        final int y = pos.getY();
        if (y < this.minY || y > this.maxY) {
            return Blocks.VOID_AIR.defaultBlockState();
        }
        final int x = pos.getX();
        final int z = pos.getZ();
        final ChunkAccess chunk = this.getChunk(x >> 4, z >> 4, ChunkStatus.FULL, true);
        return chunk.getBlockState(x, y, z);
    }
    
    @Override
    public FluidState getFluidState(final BlockPos pos) {
        final int y = pos.getY();
        if (y < this.minY || y > this.maxY) {
            return Fluids.EMPTY.defaultFluidState();
        }
        final LevelChunk chunkAt = this.getChunkAt(pos);
        return chunkAt.getFluidState(pos);
    }
    
    public boolean isBrightOutside() {
        return !this.dimensionType().hasFixedTime() && this.skyDarken < 4;
    }
    
    public boolean isDarkOutside() {
        return !this.dimensionType().hasFixedTime() && !this.isBrightOutside();
    }
    
    @Override
    public void playSound(final Entity entity, final BlockPos pos, final SoundEvent sound, final SoundSource category, final float volume, final float pitch) {
        this.playSound(entity, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, category, volume, pitch);
    }
    
    public abstract void playSeededSound(final Entity p0, final double p1, final double p2, final double p3, final Holder<SoundEvent> p4, final SoundSource p5, final float p6, final float p7, final long p8);
    
    public void playSeededSound(final Entity entity, final double x, final double y, final double z, final SoundEvent sound, final SoundSource source, final float volume, final float pitch, final long seed) {
        this.playSeededSound(entity, x, y, z, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), source, volume, pitch, seed);
    }
    
    public abstract void playSeededSound(final Entity p0, final Entity p1, final Holder<SoundEvent> p2, final SoundSource p3, final float p4, final float p5, final long p6);
    
    public void playSound(final Entity entity, final double x, final double y, final double z, final SoundEvent sound, final SoundSource source) {
        this.playSound(entity, x, y, z, sound, source, 1.0f, 1.0f);
    }
    
    public void playSound(final Entity entity, final double x, final double y, final double z, final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
        this.playSeededSound(entity, x, y, z, sound, source, volume, pitch, this.threadSafeRandom.nextLong());
    }
    
    public void playSound(final Entity entity, final double x, final double y, final double z, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch) {
        this.playSeededSound(entity, x, y, z, sound, source, volume, pitch, this.threadSafeRandom.nextLong());
    }
    
    public void playSound(final Entity entity, final Entity sourceEntity, final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
        this.playSeededSound(entity, sourceEntity, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), source, volume, pitch, this.threadSafeRandom.nextLong());
    }
    
    public void playLocalSound(final BlockPos pos, final SoundEvent sound, final SoundSource source, final float volume, final float pitch, final boolean distanceDelay) {
        this.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, source, volume, pitch, distanceDelay);
    }
    
    public void playLocalSound(final Entity entity, final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
    }
    
    public void playLocalSound(final double x, final double y, final double z, final SoundEvent sound, final SoundSource source, final float volume, final float pitch, final boolean distanceDelay) {
    }
    
    public void playPlayerSound(final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
    }
    
    @Override
    public void addParticle(final ParticleOptions options, final double x, final double y, final double z, final double xSpeed, final double ySpeed, final double zSpeed) {
    }
    
    public void addParticle(final ParticleOptions options, final boolean overrideLimiter, final boolean alwaysShow, final double x, final double y, final double z, final double xSpeed, final double ySpeed, final double zSpeed) {
    }
    
    public void addAlwaysVisibleParticle(final ParticleOptions options, final double x, final double y, final double z, final double xSpeed, final double ySpeed, final double zSpeed) {
    }
    
    public void addAlwaysVisibleParticle(final ParticleOptions options, final boolean overrideLimiter, final double x, final double y, final double z, final double xSpeed, final double ySpeed, final double zSpeed) {
    }
    
    public final void execute(final Runnable task) {
        task.run();
    }
    
    public void addBlockEntityTicker(final TickingBlockEntity ticker) {
        (this.tickingBlockEntities ? this.pendingBlockEntityTickers : this.blockEntityTickers).add(ticker);
    }
    
    public void tickBlockEntities() {
        if (!this.tickBlockEntities) {
            this.pendingBlockEntityTickers.clear();
            this.blockEntityTickers.clear();
            return;
        }
        this.tickingBlockEntities = true;
        if (!this.pendingBlockEntityTickers.isEmpty()) {
            this.blockEntityTickers.addAll(this.pendingBlockEntityTickers);
            this.pendingBlockEntityTickers.clear();
        }
        final boolean runsNormally = this.tickRateManager().runsNormally();
        int tickedEntities = 0;
        this.tileTickPosition = 0;
        while (this.tileTickPosition < this.blockEntityTickers.size()) {
            final TickingBlockEntity tickingBlockEntity = this.blockEntityTickers.get(this.tileTickPosition);
            if (tickingBlockEntity.isRemoved()) {
                ((BlockEntityTickersList)this.blockEntityTickers).markAsRemoved(this.tileTickPosition);
            }
            else if (runsNormally && this.shouldTickBlocksAt(tickingBlockEntity.getPos())) {
                tickingBlockEntity.tick();
                if (!UniverseConfig.enableParallelWorldTicking && (++tickedEntities & 0x7) == 0x0) {
                    this.moonrise$midTickTasks();
                }
            }
            ++this.tileTickPosition;
        }
        ((BlockEntityTickersList)this.blockEntityTickers).removeMarkedEntries();
        this.tickingBlockEntities = false;
    }
    
    public <T extends Entity> void guardEntityTick(final Consumer<T> action, final T entity) {
        try {
            action.accept(entity);
        }
        catch (final Throwable var6) {
            final String msg = String.format("Entity threw exception at %s:%s,%s,%s", entity.level().getWorld().getName(), entity.getX(), entity.getY(), entity.getZ());
            MinecraftServer.LOGGER.error(msg, var6);
            this.getCraftServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException(msg, var6)));
            entity.discard(EntityRemoveEvent.Cause.DISCARD);
        }
        this.moonrise$midTickTasks();
    }
    
    @Override
    public boolean noCollision(final Entity entity, final AABB box) {
        if (entity instanceof ArmorStand && !entity.level().paperConfig().entities.armorStands.doCollisionEntityLookups) {
            return false;
        }
        final int flags = (entity == null) ? 12 : 8;
        return !CollisionUtil.getCollisionsForBlocksOrWorldBorder(this, entity, box, null, null, flags, null) && !CollisionUtil.getEntityHardCollisions(this, entity, box, null, flags, null);
    }
    
    public boolean shouldTickDeath(final Entity entity) {
        return true;
    }
    
    public boolean shouldTickBlocksAt(final long chunkPos) {
        return true;
    }
    
    public boolean shouldTickBlocksAt(final BlockPos pos) {
        return this.shouldTickBlocksAt(ChunkPos.asLong(pos));
    }
    
    public void explode(final Entity source, final double x, final double y, final double z, final float radius, final ExplosionInteraction explosionInteraction) {
        this.explode(source, Explosion.getDefaultDamageSource(this, source), null, x, y, z, radius, false, explosionInteraction, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, Level.DEFAULT_EXPLOSION_BLOCK_PARTICLES, SoundEvents.GENERIC_EXPLODE);
    }
    
    public void explode(final Entity source, final double x, final double y, final double z, final float radius, final boolean fire, final ExplosionInteraction explosionInteraction) {
        this.explode(source, Explosion.getDefaultDamageSource(this, source), null, x, y, z, radius, fire, explosionInteraction, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, Level.DEFAULT_EXPLOSION_BLOCK_PARTICLES, SoundEvents.GENERIC_EXPLODE);
    }
    
    public void explode(final Entity source, final DamageSource damageSource, final ExplosionDamageCalculator damageCalculator, final Vec3 pos, final float radius, final boolean fire, final ExplosionInteraction explosionInteraction) {
        this.explode(source, damageSource, damageCalculator, pos.x(), pos.y(), pos.z(), radius, fire, explosionInteraction, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, Level.DEFAULT_EXPLOSION_BLOCK_PARTICLES, SoundEvents.GENERIC_EXPLODE);
    }
    
    public void explode(final Entity source, final DamageSource damageSource, final ExplosionDamageCalculator damageCalculator, final double x, final double y, final double z, final float radius, final boolean fire, final ExplosionInteraction explosionInteraction) {
        this.explode(source, damageSource, damageCalculator, x, y, z, radius, fire, explosionInteraction, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, Level.DEFAULT_EXPLOSION_BLOCK_PARTICLES, SoundEvents.GENERIC_EXPLODE);
    }
    
    public abstract void explode(final Entity p0, final DamageSource p1, final ExplosionDamageCalculator p2, final double p3, final double p4, final double p5, final float p6, final boolean p7, final ExplosionInteraction p8, final ParticleOptions p9, final ParticleOptions p10, final WeightedList<ExplosionParticleInfo> p11, final Holder<SoundEvent> p12);
    
    public abstract String gatherChunkSourceStats();
    
    @Override
    public BlockEntity getBlockEntity(final BlockPos pos) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThreadOrAsyncThread((ServerLevel)this, "Cannot read world asynchronously");
        }
        final BlockEntity blockEntity;
        if (!this.capturedTileEntities.isEmpty() && (blockEntity = this.capturedTileEntities.get(pos)) != null) {
            return blockEntity;
        }
        final int y = pos.getY();
        if (y < this.minY || y > this.maxY) {
            return null;
        }
        return (!this.isClientSide() && !TickThread.isTickThread()) ? null : this.getChunkAt(pos).getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE);
    }
    
    public void setBlockEntity(final BlockEntity blockEntity) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread((ServerLevel)this, "Cannot modify world asynchronously");
        }
        final BlockPos blockPos = blockEntity.getBlockPos();
        if (this.isInValidBounds(blockPos)) {
            if (this.captureBlockStates) {
                this.capturedTileEntities.put(blockPos.immutable(), blockEntity);
                return;
            }
            this.getChunkAt(blockPos).addAndRegisterBlockEntity(blockEntity);
        }
    }
    
    public void removeBlockEntity(final BlockPos pos) {
        if (this.isInValidBounds(pos)) {
            this.getChunkAt(pos).removeBlockEntity(pos);
        }
    }
    
    public boolean isLoaded(final BlockPos pos) {
        return this.isInValidBounds(pos) && this.getChunkSource().hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }
    
    public boolean loadedAndEntityCanStandOnFace(final BlockPos pos, final Entity entity, final Direction direction) {
        final int y = pos.getY();
        if (y < this.minY || y > this.maxY) {
            return false;
        }
        final ChunkAccess chunk = this.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), ChunkStatus.FULL, false);
        return chunk != null && chunk.getBlockState(pos).entityCanStandOnFace(this, pos, entity, direction);
    }
    
    public boolean loadedAndEntityCanStandOn(final BlockPos pos, final Entity entity) {
        return this.loadedAndEntityCanStandOnFace(pos, entity, Direction.UP);
    }
    
    public void updateSkyBrightness() {
        this.skyDarken = (int)(15.0f - this.environmentAttributes().getDimensionValue(EnvironmentAttributes.SKY_LIGHT_LEVEL));
    }
    
    public void setSpawnSettings(final boolean spawnSettings) {
        this.getChunkSource().setSpawnSettings(spawnSettings);
    }
    
    public abstract void setRespawnData(final LevelData.RespawnData p0);
    
    public abstract LevelData.RespawnData getRespawnData();
    
    public LevelData.RespawnData getWorldBorderAdjustedRespawnData(final LevelData.RespawnData respawnData) {
        final WorldBorder worldBorder = this.getWorldBorder();
        if (!worldBorder.isWithinBounds(respawnData.pos())) {
            final BlockPos heightmapPos = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(worldBorder.getCenterX(), 0.0, worldBorder.getCenterZ()));
            return LevelData.RespawnData.of(respawnData.dimension(), heightmapPos, respawnData.yaw(), respawnData.pitch());
        }
        return respawnData;
    }
    
    protected void prepareWeather() {
        if (this.levelData.isRaining()) {
            this.rainLevel = 1.0f;
            if (this.levelData.isThundering()) {
                this.thunderLevel = 1.0f;
            }
        }
    }
    
    @Override
    public void close() throws IOException {
        this.getChunkSource().close();
    }
    
    @Override
    public BlockGetter getChunkForCollisions(final int chunkX, final int chunkZ) {
        return this.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
    }
    
    @Override
    public List<Entity> getEntities(final Entity entity, final AABB boundingBox, final Predicate<? super Entity> predicate) {
        final List<Entity> list = (List<Entity>)Lists.newArrayList();
        final List<Entity> ret = new SimpleEntityList<Entity>();
        this.moonrise$getEntityLookup().getEntities(entity, boundingBox, ret, predicate);
        PlatformHooks.get().addToGetEntities(this, entity, boundingBox, predicate, ret);
        return ret;
    }
    
    @Override
    public <T extends Entity> List<T> getEntities(final EntityTypeTest<Entity, T> entityTypeTest, final AABB bounds, final Predicate<? super T> predicate) {
        final List<T> list = new SimpleEntityList<T>();
        this.getEntities(entityTypeTest, bounds, predicate, list);
        return list;
    }
    
    public <T extends Entity> void getEntities(final EntityTypeTest<Entity, T> entityTypeTest, final AABB bounds, final Predicate<? super T> predicate, final List<? super T> output) {
        this.getEntities(entityTypeTest, bounds, predicate, output, Integer.MAX_VALUE);
    }
    
    public <T extends Entity> void getEntities(final EntityTypeTest<Entity, T> entityTypeTest, final AABB boundingBox, final Predicate<? super T> predicate, final List<? super T> into, final int maxCount) {
        if (entityTypeTest instanceof final EntityType entityType) {
            final EntityType<T> byType = entityType;
            if (maxCount != Integer.MAX_VALUE) {
                this.moonrise$getEntityLookup().getEntities(byType, boundingBox, (List<? super Entity>)into, (Predicate<? super Entity>)predicate, maxCount);
                PlatformHooks.get().addToGetEntities(this, entityTypeTest, boundingBox, predicate, into, maxCount);
                return;
            }
            this.moonrise$getEntityLookup().getEntities(byType, boundingBox, (List<? super Entity>)into, (Predicate<? super Entity>)predicate);
            PlatformHooks.get().addToGetEntities(this, entityTypeTest, boundingBox, predicate, into, maxCount);
        }
        else if (entityTypeTest == null) {
            if (maxCount != Integer.MAX_VALUE) {
                this.moonrise$getEntityLookup().getEntities(null, boundingBox, (List<Entity>)into, (Predicate<? super Entity>)predicate, maxCount);
                PlatformHooks.get().addToGetEntities(this, entityTypeTest, boundingBox, predicate, into, maxCount);
                return;
            }
            this.moonrise$getEntityLookup().getEntities(null, boundingBox, (List<Entity>)into, (Predicate<? super Entity>)predicate);
            PlatformHooks.get().addToGetEntities(this, entityTypeTest, boundingBox, predicate, into, maxCount);
        }
        else {
            final Class<? extends Entity> base = entityTypeTest.getBaseClass();
            Predicate<? super T> modifiedPredicate;
            if (predicate == null) {
                modifiedPredicate = (obj -> entityTypeTest.tryCast(obj) != null);
            }
            else {
                modifiedPredicate = (obj -> {
                    final Entity casted = entityTypeTest.tryCast(obj);
                    return casted != null && predicate.test(casted);
                });
            }
            if (base == null || base == Entity.class) {
                if (maxCount != Integer.MAX_VALUE) {
                    this.moonrise$getEntityLookup().getEntities(null, boundingBox, (List<Entity>)into, (Predicate<? super Entity>)modifiedPredicate, maxCount);
                    PlatformHooks.get().addToGetEntities(this, entityTypeTest, boundingBox, predicate, into, maxCount);
                    return;
                }
                this.moonrise$getEntityLookup().getEntities(null, boundingBox, (List<Entity>)into, (Predicate<? super Entity>)modifiedPredicate);
                PlatformHooks.get().addToGetEntities(this, entityTypeTest, boundingBox, predicate, into, maxCount);
            }
            else {
                if (maxCount != Integer.MAX_VALUE) {
                    this.moonrise$getEntityLookup().getEntities(base, (Entity)null, boundingBox, (List<? super Entity>)into, (Predicate<? super Entity>)modifiedPredicate, maxCount);
                    PlatformHooks.get().addToGetEntities(this, entityTypeTest, boundingBox, predicate, into, maxCount);
                    return;
                }
                this.moonrise$getEntityLookup().getEntities(base, (Entity)null, boundingBox, (List<? super Entity>)into, (Predicate<? super Entity>)modifiedPredicate);
                PlatformHooks.get().addToGetEntities(this, entityTypeTest, boundingBox, predicate, into, maxCount);
            }
        }
    }
    
    public org.bukkit.entity.Entity[] getChunkEntities(final int chunkX, final int chunkZ) {
        final ChunkEntitySlices slices = this.moonrise$getEntityLookup().getChunk(chunkX, chunkZ);
        if (slices == null) {
            return new org.bukkit.entity.Entity[0];
        }
        final List<org.bukkit.entity.Entity> ret = new ArrayList<org.bukkit.entity.Entity>();
        for (final Entity entity : slices.getAllEntities()) {
            final org.bukkit.entity.Entity bukkit = entity.getBukkitEntity();
            if (bukkit != null && bukkit.isValid()) {
                ret.add(bukkit);
            }
        }
        return ret.toArray(new org.bukkit.entity.Entity[0]);
    }
    
    public <T extends Entity> boolean hasEntities(final EntityTypeTest<Entity, T> entityTypeTest, final AABB bounds, final Predicate<? super T> predicate) {
        final MutableBoolean mutableBoolean = new MutableBoolean();
        this.getEntities().get(entityTypeTest, bounds, value -> {
            if (predicate.test(value)) {
                mutableBoolean.setTrue();
                return AbortableIterationConsumer.Continuation.ABORT;
            }
            else {
                if (value instanceof final EnderDragon enderDragon) {
                    enderDragon.getSubEntities();
                    final EnderDragonPart[] array;
                    final int length = array.length;
                    int i = 0;
                    while (i < length) {
                        final EnderDragonPart enderDragonPart = array[i];
                        final Entity entity = entityTypeTest.tryCast(enderDragonPart);
                        if (entity != null && predicate.test(entity)) {
                            mutableBoolean.setTrue();
                            return AbortableIterationConsumer.Continuation.ABORT;
                        }
                        else {
                            ++i;
                        }
                    }
                }
                return AbortableIterationConsumer.Continuation.CONTINUE;
            }
        });
        return mutableBoolean.isTrue();
    }
    
    public List<Entity> getPushableEntities(final Entity entity, final AABB boundingBox) {
        return this.getEntities(entity, boundingBox, EntitySelector.pushableBy(entity));
    }
    
    public abstract Entity getEntity(final int p0);
    
    public Entity getEntity(final UUID uuid) {
        return this.getEntities().get(uuid);
    }
    
    public Entity getEntityInAnyDimension(final UUID id) {
        return this.getEntity(id);
    }
    
    public net.minecraft.world.entity.player.Player getPlayerInAnyDimension(final UUID id) {
        return this.getPlayerByUUID(id);
    }
    
    public abstract Collection<EnderDragonPart> dragonParts();
    
    public void blockEntityChanged(final BlockPos pos) {
        final LevelChunk chunk = this.getChunkIfLoaded(pos);
        if (chunk != null) {
            chunk.markUnsaved();
        }
    }
    
    public void onBlockEntityAdded(final BlockEntity entity) {
    }
    
    public long getDayTime() {
        return this.levelData.getDayTime();
    }
    
    public boolean mayInteract(final Entity entity, final BlockPos pos) {
        return true;
    }
    
    public void broadcastEntityEvent(final Entity entity, final byte state) {
    }
    
    public void broadcastDamageEvent(final Entity entity, final DamageSource damageSource) {
    }
    
    public void blockEvent(final BlockPos pos, final Block block, final int eventId, final int eventParam) {
        this.getBlockState(pos).triggerEvent(this, pos, eventId, eventParam);
    }
    
    @Override
    public LevelData getLevelData() {
        return this.levelData;
    }
    
    public abstract TickRateManager tickRateManager();
    
    public float getThunderLevel(final float partialTick) {
        return Mth.lerp(partialTick, this.oThunderLevel, this.thunderLevel) * this.getRainLevel(partialTick);
    }
    
    public void setThunderLevel(final float level) {
        final float f = Mth.clamp(level, 0.0f, 1.0f);
        this.oThunderLevel = f;
        this.thunderLevel = f;
    }
    
    public float getRainLevel(final float partialTick) {
        return Mth.lerp(partialTick, this.oRainLevel, this.rainLevel);
    }
    
    public void setRainLevel(final float level) {
        final float f = Mth.clamp(level, 0.0f, 1.0f);
        this.oRainLevel = f;
        this.rainLevel = f;
    }
    
    public boolean canHaveWeather() {
        return this.hasSkyLight && !this.dimensionType().hasCeiling() && this.dimension() != Level.END;
    }
    
    public boolean isThundering() {
        return this.isThundering;
    }
    
    public boolean isRaining() {
        return this.isRaining;
    }
    
    public boolean isRainingAt(final BlockPos pos) {
        return this.precipitationAt(pos) == Biome.Precipitation.RAIN;
    }
    
    public Biome.Precipitation precipitationAt(final BlockPos pos) {
        if (!this.isRaining()) {
            return Biome.Precipitation.NONE;
        }
        if (!this.canSeeSky(pos)) {
            return Biome.Precipitation.NONE;
        }
        if (this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() > pos.getY()) {
            return Biome.Precipitation.NONE;
        }
        final Biome biome = this.getBiome(pos).value();
        return biome.getPrecipitationAt(pos, this.getSeaLevel());
    }
    
    public abstract MapItemSavedData getMapData(final MapId p0);
    
    public void globalLevelEvent(final int id, final BlockPos pos, final int data) {
    }
    
    public CrashReportCategory fillReportDetails(final CrashReport report) {
        final CrashReportCategory crashReportCategory = report.addCategory("Affected level", 1);
        crashReportCategory.setDetail("All players", () -> {
            final List<? extends net.minecraft.world.entity.player.Player> list = this.players();
            return list.size() + " total; " + (String)list.stream().map(net.minecraft.world.entity.player.Player::debugInfo).collect(Collectors.joining(", "));
        });
        final CrashReportCategory crashReportCategory2 = crashReportCategory;
        final String name = "Chunk stats";
        final ChunkSource chunkSource = this.getChunkSource();
        Objects.requireNonNull(chunkSource);
        crashReportCategory2.setDetail(name, (CrashReportDetail<String>)chunkSource::gatherStats);
        crashReportCategory.setDetail("Level dimension", () -> this.dimension().identifier().toString());
        try {
            this.levelData.fillCrashReportCategory(crashReportCategory, this);
        }
        catch (final Throwable var4) {
            crashReportCategory.setDetailError("Level Data Unobtainable", var4);
        }
        return crashReportCategory;
    }
    
    public abstract void destroyBlockProgress(final int p0, final BlockPos p1, final int p2);
    
    public void createFireworks(final double x, final double y, final double z, final double xSpeed, final double ySpeed, final double zSpeed, final List<FireworkExplosion> explosions) {
    }
    
    public abstract Scoreboard getScoreboard();
    
    public void updateNeighbourForOutputSignal(final BlockPos pos, final Block block) {
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos = pos.relative(direction);
            final LevelChunk chunk = this.getChunkIfLoaded(blockPos);
            if (chunk != null) {
                BlockState blockState = chunk.getBlockState(blockPos);
                if (blockState.is(Blocks.COMPARATOR)) {
                    this.neighborChanged(blockState, blockPos, block, null, false);
                }
                else {
                    if (!blockState.isRedstoneConductor(this, blockPos)) {
                        continue;
                    }
                    blockPos = blockPos.relative(direction);
                    blockState = this.getBlockState(blockPos);
                    if (!blockState.is(Blocks.COMPARATOR)) {
                        continue;
                    }
                    this.neighborChanged(blockState, blockPos, block, null, false);
                }
            }
        }
    }
    
    @Override
    public int getSkyDarken() {
        return this.skyDarken;
    }
    
    public void setSkyFlashTime(final int timeFlash) {
    }
    
    public void sendPacketToServer(final Packet<?> packet) {
        throw new UnsupportedOperationException("Can't send packets to server unless you're on the client.");
    }
    
    @Override
    public Holder<Biome> getBiome(final BlockPos pos) {
        return this.biomeManager.getBiome(pos);
    }
    
    @Override
    public Difficulty getDifficulty() {
        return this.cachedDifficulty;
    }
    
    @Override
    public DimensionType dimensionType() {
        return this.cachedDimensionType;
    }
    
    public Holder<DimensionType> dimensionTypeRegistration() {
        return this.dimensionTypeRegistration;
    }
    
    public ResourceKey<Level> dimension() {
        return this.dimension;
    }
    
    @Override
    public RandomSource getRandom() {
        return this.random;
    }
    
    @Override
    public boolean isStateAtPosition(final BlockPos pos, final Predicate<BlockState> state) {
        return state.test(this.getBlockState(pos));
    }
    
    @Override
    public boolean isFluidAtPosition(final BlockPos pos, final Predicate<FluidState> predicate) {
        return predicate.test(this.getFluidState(pos));
    }
    
    public abstract RecipeAccess recipeAccess();
    
    public BlockPos getBlockRandomPos(final int x, final int y, final int z, final int yMask) {
        this.randValue = this.randValue * 3 + 1013904223;
        final int i = this.randValue >> 2;
        return new BlockPos(x + (i & 0xF), y + (i >> 16 & yMask), z + (i >> 8 & 0xF));
    }
    
    public boolean noSave() {
        return false;
    }
    
    @Override
    public BiomeManager getBiomeManager() {
        return this.biomeManager;
    }
    
    public final boolean isDebug() {
        return this.isDebug;
    }
    
    public abstract LevelEntityGetter<Entity> getEntities();
    
    @Override
    public long nextSubTickCount() {
        return this.subTickCount++;
    }
    
    @Override
    public RegistryAccess registryAccess() {
        return this.registryAccess;
    }
    
    public DamageSources damageSources() {
        return this.damageSources;
    }
    
    @Override
    public abstract EnvironmentAttributeSystem environmentAttributes();
    
    public abstract PotionBrewing potionBrewing();
    
    public abstract FuelValues fuelValues();
    
    public int getClientLeafTintColor(final BlockPos pos) {
        return 0;
    }
    
    public PalettedContainerFactory palettedContainerFactory() {
        return this.palettedContainerFactory;
    }
    
    public WireHandler getWireHandler() {
        return null;
    }
    
    public final int getEntityCount() {
        return this.moonrise$getEntityLookup().getEntityCount();
    }
    
    static {
        RESOURCE_KEY_CODEC = ResourceKey.codec((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION);
        OVERWORLD = ResourceKey.create((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION, Identifier.withDefaultNamespace("overworld"));
        NETHER = ResourceKey.create((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION, Identifier.withDefaultNamespace("the_nether"));
        END = ResourceKey.create((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION, Identifier.withDefaultNamespace("the_end"));
        Level.SPOOF = null;
        DEFAULT_EXPLOSION_BLOCK_PARTICLES = WeightedList.builder().add(new ExplosionParticleInfo(ParticleTypes.POOF, 0.5f, 1.0f)).add(new ExplosionParticleInfo(ParticleTypes.SMOKE, 1.0f, 1.0f)).build();
        AIR_FLUIDSTATE = Fluids.EMPTY.defaultFluidState();
    }
    
    public enum ExplosionInteraction implements StringRepresentable
    {
        NONE("none"), 
        BLOCK("block"), 
        MOB("mob"), 
        TNT("tnt"), 
        TRIGGER("trigger"), 
        STANDARD("standard");
        
        public static final Codec<ExplosionInteraction> CODEC;
        private final String id;
        
        private ExplosionInteraction(final String id) {
            this.id = id;
        }
        
        @Override
        public String getSerializedName() {
            return this.id;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(ExplosionInteraction::values);
        }
    }
}
