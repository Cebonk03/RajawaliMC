// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.SharedConstants;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.stream.Stream;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Direction;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.structures.NetherFortressStructure;
import net.minecraft.util.random.WeightedList;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import com.destroystokyo.paper.exception.ServerInternalException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.bukkit.entity.Ageable;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.util.Mth;
import net.minecraft.util.VisibleForDebug;
import java.util.function.Consumer;
import net.minecraft.server.level.ChunkMap;
import java.util.Iterator;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import java.util.Objects;
import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;
import org.bukkit.entity.SpawnCategory;
import net.minecraft.world.level.storage.LevelData;
import org.bukkit.craftbukkit.util.CraftSpawnCategory;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.Mob;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import org.slf4j.Logger;

public final class NaturalSpawner
{
    private static final Logger LOGGER;
    private static final int MIN_SPAWN_DISTANCE = 24;
    public static final int SPAWN_DISTANCE_CHUNK = 8;
    public static final int SPAWN_DISTANCE_BLOCK = 128;
    public static final int INSCRIBED_SQUARE_SPAWN_DISTANCE_CHUNK;
    static final int MAGIC_NUMBER;
    public static final MobCategory[] SPAWNING_CATEGORIES;
    
    private NaturalSpawner() {
    }
    
    public static SpawnState createState(final int spawnableChunkCount, final Entity[] entities, final ChunkGetter chunkGetter, final LocalMobCapCalculator calculator, final boolean countMobs) {
        final PotentialCalculator potentialCalculator = new PotentialCalculator();
        final Object2IntOpenHashMap<MobCategory> map = new Object2IntOpenHashMap<MobCategory>();
        for (final Entity entity : entities) {
            Label_0173: {
                if (entity instanceof final Mob mob) {
                    if (mob.isPersistenceRequired() || mob.requiresCustomPersistence()) {
                        break Label_0173;
                    }
                }
                final MobCategory category = entity.getType().getCategory();
                if (category != MobCategory.MISC) {
                    if (entity.level().paperConfig().entities.spawning.countAllMobsForSpawning || entity.spawnReason == CreatureSpawnEvent.SpawnReason.NATURAL || entity.spawnReason == CreatureSpawnEvent.SpawnReason.CHUNK_GEN) {
                        final BlockPos blockPos = entity.blockPosition();
                        chunkGetter.query(ChunkPos.asLong(blockPos), chunk -> {
                            final MobSpawnSettings.MobSpawnCost mobSpawnCost = getRoughBiome(blockPos, chunk).getMobSettings().getMobSpawnCost(entity.getType());
                            if (mobSpawnCost != null) {
                                potentialCalculator.addCharge(entity.blockPosition(), mobSpawnCost.charge());
                            }
                            if (calculator != null && entity instanceof Mob) {
                                calculator.addMob(chunk.getPos(), category);
                            }
                            map.addTo(category, 1);
                            if (countMobs) {
                                chunk.level.getChunkSource().chunkMap.updatePlayerMobTypeMap(entity);
                            }
                            return;
                        });
                    }
                }
            }
        }
        return new SpawnState(spawnableChunkCount, map, potentialCalculator, calculator);
    }
    
    public static SpawnState createState(final int spawnableChunkCount, final Entity[] entities, final ServerLevel level) {
        final PotentialCalculator potentialCalculator = new PotentialCalculator();
        final Object2IntOpenHashMap<MobCategory> map = new Object2IntOpenHashMap<MobCategory>();
        final Long2ObjectOpenHashMap<int[]> chunkCap = new Long2ObjectOpenHashMap<int[]>();
        final boolean countAllMobsForSpawning = level.paperConfig().entities.spawning.countAllMobsForSpawning;
        for (final Entity entity : entities) {
            Label_0262: {
                if (entity instanceof final Mob mob) {
                    if (mob.isPersistenceRequired() || mob.requiresCustomPersistence()) {
                        break Label_0262;
                    }
                }
                final MobCategory category = entity.getType().getCategory();
                if (category != MobCategory.MISC) {
                    if (countAllMobsForSpawning || entity.spawnReason == CreatureSpawnEvent.SpawnReason.NATURAL || entity.spawnReason == CreatureSpawnEvent.SpawnReason.CHUNK_GEN) {
                        final LevelChunk chunk = level.chunkSource.fullChunks.get(entity.chunkPosition().longKey);
                        if (chunk != null) {
                            final MobSpawnSettings.MobSpawnCost mobSpawnCost = getRoughBiome(entity.blockPosition(), chunk).getMobSettings().getMobSpawnCost(entity.getType());
                            if (mobSpawnCost != null) {
                                potentialCalculator.addCharge(entity.blockPosition(), mobSpawnCost.charge());
                            }
                            map.addTo(category, 1);
                            final int index = entity.getType().getCategory().ordinal();
                            final int[] array = chunkCap.computeIfAbsent(chunk.coordinateKey, k -> new int[ServerPlayer.MOBCATEGORY_TOTAL_ENUMS]);
                            final int n = index;
                            ++array[n];
                        }
                    }
                }
            }
        }
        return new SpawnState(spawnableChunkCount, map, potentialCalculator, null, chunkCap);
    }
    
    static Biome getRoughBiome(final BlockPos pos, final ChunkAccess chunk) {
        return chunk.getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ())).value();
    }
    
    public static List<MobCategory> getFilteredSpawningCategories(final SpawnState spawnState, final boolean spawnFriendlies, final boolean spawnEnemies, final boolean spawnPassives, final ServerLevel level) {
        final LevelData worlddata = level.getLevelData();
        final List<MobCategory> list = new ArrayList<MobCategory>(NaturalSpawner.SPAWNING_CATEGORIES.length);
        for (final MobCategory mobCategory : NaturalSpawner.SPAWNING_CATEGORIES) {
            boolean spawnThisTick = true;
            int limit = mobCategory.getMaxInstancesPerChunk();
            final SpawnCategory spawnCategory = CraftSpawnCategory.toBukkit(mobCategory);
            if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                spawnThisTick = (level.ticksPerSpawnCategory[spawnCategory.ordinal()] != 0L && worlddata.getGameTime() % level.ticksPerSpawnCategory[spawnCategory.ordinal()] == 0L);
                limit = level.getWorld().getSpawnLimit(spawnCategory);
            }
            if (spawnThisTick) {
                if (limit != 0) {
                    if ((spawnFriendlies || !mobCategory.isFriendly()) && (spawnEnemies || mobCategory.isFriendly()) && (spawnPassives || !mobCategory.isPersistent()) && (level.paperConfig().entities.spawning.perPlayerMobSpawns || spawnState.canSpawnForCategoryGlobal(mobCategory, limit))) {
                        list.add(mobCategory);
                    }
                }
            }
        }
        return list;
    }
    
    public static void spawnForChunk(final ServerLevel level, final LevelChunk chunk, final SpawnState spawnState, final List<MobCategory> categories) {
        final boolean perPlayerMobSpawns = level.paperConfig().entities.spawning.perPlayerMobSpawns;
        final ReferenceList<ServerPlayer> inRange = perPlayerMobSpawns ? level.moonrise$getNearbyPlayers().getPlayers(chunk.getPos(), NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE) : null;
        for (final MobCategory mobCategory : categories) {
            int maxSpawns = Integer.MAX_VALUE;
            boolean canSpawn;
            if (perPlayerMobSpawns) {
                int limit = mobCategory.getMaxInstancesPerChunk();
                final SpawnCategory spawnCategory = CraftSpawnCategory.toBukkit(mobCategory);
                if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                    limit = level.getWorld().getSpawnLimit(spawnCategory);
                }
                int minDiff = Integer.MAX_VALUE;
                if (inRange != null) {
                    final ServerPlayer[] backingSet = inRange.getRawDataUnchecked();
                    for (int k = 0, len = inRange.size(); k < len; ++k) {
                        minDiff = Math.min(limit - level.getChunkSource().chunkMap.getMobCountNear(backingSet[k], mobCategory), minDiff);
                    }
                }
                maxSpawns = ((minDiff == Integer.MAX_VALUE) ? 0 : minDiff);
                canSpawn = (maxSpawns > 0);
            }
            else {
                canSpawn = spawnState.canSpawnForCategoryLocal(mobCategory, chunk.getPos());
            }
            if (canSpawn) {
                final MobCategory category = mobCategory;
                Objects.requireNonNull(spawnState);
                final SpawnPredicate filter = spawnState::canSpawn;
                Objects.requireNonNull(spawnState);
                final AfterSpawnCallback callback = spawnState::afterSpawn;
                final int maxSpawns2 = maxSpawns;
                Consumer<Entity> trackEntity;
                if (level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                    final ChunkMap chunkMap = level.getChunkSource().chunkMap;
                    Objects.requireNonNull(chunkMap);
                    trackEntity = chunkMap::updatePlayerMobTypeMap;
                }
                else {
                    trackEntity = null;
                }
                spawnCategoryForChunk(category, level, chunk, filter, callback, maxSpawns2, trackEntity);
            }
        }
    }
    
    public static int globalLimitForCategory(final ServerLevel level, final MobCategory category, final int spawnableChunkCount) {
        final int categoryLimit = level.getWorld().getSpawnLimitUnsafe(CraftSpawnCategory.toBukkit(category));
        if (categoryLimit < 1) {
            return categoryLimit;
        }
        return categoryLimit * spawnableChunkCount / NaturalSpawner.MAGIC_NUMBER;
    }
    
    public static void spawnCategoryForChunk(final MobCategory category, final ServerLevel level, final LevelChunk chunk, final SpawnPredicate filter, final AfterSpawnCallback callback) {
        spawnCategoryForChunk(category, level, chunk, filter, callback, Integer.MAX_VALUE, null);
    }
    
    public static void spawnCategoryForChunk(final MobCategory category, final ServerLevel level, final LevelChunk chunk, final SpawnPredicate filter, final AfterSpawnCallback callback, final int maxSpawns, final Consumer<Entity> trackEntity) {
        final BlockPos randomPosWithin = getRandomPosWithin(level, chunk);
        if (randomPosWithin.getY() >= level.getMinY() + 1) {
            spawnCategoryForPosition(category, level, chunk, randomPosWithin, filter, callback, maxSpawns, trackEntity);
        }
    }
    
    @VisibleForDebug
    public static void spawnCategoryForPosition(final MobCategory category, final ServerLevel level, final BlockPos pos) {
        spawnCategoryForPosition(category, level, level.getChunk(pos), pos, (entityType, spawnPos, chunk) -> true, (mob, chunk) -> {});
    }
    
    public static void spawnCategoryForPosition(final MobCategory category, final ServerLevel level, final ChunkAccess chunk, final BlockPos pos, final SpawnPredicate filter, final AfterSpawnCallback callback) {
        spawnCategoryForPosition(category, level, chunk, pos, filter, callback, Integer.MAX_VALUE, null);
    }
    
    public static void spawnCategoryForPosition(final MobCategory category, final ServerLevel level, final ChunkAccess chunk, final BlockPos pos, final SpawnPredicate filter, final AfterSpawnCallback callback, final int maxSpawns, final Consumer<Entity> trackEntity) {
        if (!(chunk instanceof LevelChunk)) {
            return;
        }
        final LevelChunk levelChunk = (LevelChunk)chunk;
        final StructureManager structureManager = level.structureManager();
        final ChunkGenerator generator = level.getChunkSource().getGenerator();
        int x = pos.getX();
        int z = pos.getZ();
        final int y = pos.getY();
        if (!level.getWorldBorder().isWithinBounds(x, z)) {
            return;
        }
        final BlockState blockState = levelChunk.getBlockStateFinal(x, y, z);
        if (blockState != null && !blockState.isRedstoneConductor(chunk, pos)) {
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            int i = 0;
            for (int i2 = 0; i2 < 3; ++i2) {
                final int i3 = 6;
                MobSpawnSettings.SpawnerData spawnerData = null;
                SpawnGroupData spawnGroupData = null;
                int ceil = Mth.ceil(level.random.nextFloat() * 4.0f);
                int i4 = 0;
                for (int i5 = 0; i5 < ceil; ++i5) {
                    x += level.random.nextInt(6) - level.random.nextInt(6);
                    z += level.random.nextInt(6) - level.random.nextInt(6);
                    mutableBlockPos.set(x, y, z);
                    final double d = x + 0.5;
                    final double d2 = z + 0.5;
                    final Player nearestPlayer = level.getNearestPlayer(d, y, d2, -1.0, false);
                    if (nearestPlayer != null) {
                        final double d3 = nearestPlayer.distanceToSqr(d, y, d2);
                        if (level.isLoadedAndInBounds(mutableBlockPos) && isRightDistanceToPlayerAndSpawnPoint(level, chunk, mutableBlockPos, d3)) {
                            if (spawnerData == null) {
                                final Optional<MobSpawnSettings.SpawnerData> randomSpawnMobAt = getRandomSpawnMobAt(level, structureManager, generator, category, level.random, mutableBlockPos);
                                if (randomSpawnMobAt.isEmpty()) {
                                    break;
                                }
                                spawnerData = randomSpawnMobAt.get();
                                ceil = spawnerData.minCount() + level.random.nextInt(1 + spawnerData.maxCount() - spawnerData.minCount());
                            }
                            final PreSpawnStatus doSpawning = isValidSpawnPostitionForType(level, category, structureManager, generator, spawnerData, mutableBlockPos, d3);
                            if (doSpawning == PreSpawnStatus.ABORT || doSpawning == PreSpawnStatus.CANCELLED) {
                                level.getChunkSource().chunkMap.updateFailurePlayerMobTypeMap(mutableBlockPos.getX() >> 4, mutableBlockPos.getZ() >> 4, category);
                            }
                            if (doSpawning == PreSpawnStatus.ABORT) {
                                return;
                            }
                            if (doSpawning == PreSpawnStatus.SUCCESS && filter.test(spawnerData.type(), mutableBlockPos, chunk)) {
                                final Mob mobForSpawn = getMobForSpawn(level, spawnerData.type());
                                if (mobForSpawn == null) {
                                    return;
                                }
                                mobForSpawn.snapTo(d, y, d2, level.random.nextFloat() * 360.0f, 0.0f);
                                if (isValidPositionForMob(level, mobForSpawn, d3)) {
                                    spawnGroupData = mobForSpawn.finalizeSpawn(level, level.getCurrentDifficultyAt(mobForSpawn.blockPosition()), EntitySpawnReason.NATURAL, spawnGroupData);
                                    level.addFreshEntityWithPassengers(mobForSpawn, (mobForSpawn instanceof Ocelot && !((Ageable)mobForSpawn.getBukkitEntity()).isAdult()) ? CreatureSpawnEvent.SpawnReason.OCELOT_BABY : CreatureSpawnEvent.SpawnReason.NATURAL);
                                    if (!mobForSpawn.isRemoved()) {
                                        ++i;
                                        ++i4;
                                        callback.run(mobForSpawn, chunk);
                                        if (trackEntity != null) {
                                            trackEntity.accept(mobForSpawn);
                                        }
                                    }
                                    if (i >= mobForSpawn.getMaxSpawnClusterSize() || i >= maxSpawns) {
                                        return;
                                    }
                                    if (mobForSpawn.isMaxGroupSizeReached(i4)) {
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    private static boolean isRightDistanceToPlayerAndSpawnPoint(final ServerLevel level, final ChunkAccess chunk, final BlockPos.MutableBlockPos pos, final double distance) {
        if (distance <= 576.0) {
            return false;
        }
        final LevelData.RespawnData respawnData = level.getRespawnData();
        if (respawnData.dimension() == level.dimension() && respawnData.pos().closerToCenterThan(new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5), 24.0)) {
            return false;
        }
        final ChunkPos chunkPos = new ChunkPos(pos);
        return Objects.equals(chunkPos, chunk.getPos()) || level.canSpawnEntitiesInChunk(chunkPos);
    }
    
    private static PreSpawnStatus isValidSpawnPostitionForType(final ServerLevel level, final MobCategory category, final StructureManager structureManager, final ChunkGenerator generator, final MobSpawnSettings.SpawnerData data, final BlockPos.MutableBlockPos pos, final double distance) {
        final EntityType<?> entityType = data.type();
        if (PreCreatureSpawnEvent.getHandlerList().getRegisteredListeners().length > 0) {
            final PreCreatureSpawnEvent event = new PreCreatureSpawnEvent(CraftLocation.toBukkit(pos, level), CraftEntityType.minecraftToBukkit(entityType), CreatureSpawnEvent.SpawnReason.NATURAL);
            if (!event.callEvent()) {
                if (event.shouldAbortSpawn()) {
                    return PreSpawnStatus.ABORT;
                }
                return PreSpawnStatus.CANCELLED;
            }
        }
        final boolean success = entityType.getCategory() != MobCategory.MISC && (entityType.canSpawnFarFromPlayer() || distance <= entityType.getCategory().getDespawnDistance() * entityType.getCategory().getDespawnDistance()) && entityType.canSummon() && canSpawnMobAt(level, structureManager, generator, category, data, pos) && SpawnPlacements.isSpawnPositionOk(entityType, level, pos) && SpawnPlacements.checkSpawnRules(entityType, level, EntitySpawnReason.NATURAL, pos, level.random) && level.noCollision(entityType.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5));
        return success ? PreSpawnStatus.SUCCESS : PreSpawnStatus.FAIL;
    }
    
    private static Mob getMobForSpawn(final ServerLevel level, final EntityType<?> entityType) {
        try {
            final Object create = entityType.create(level, EntitySpawnReason.NATURAL);
            if (create instanceof final Mob mob) {
                return mob;
            }
            NaturalSpawner.LOGGER.warn("Can't spawn entity of type: {}", BuiltInRegistries.ENTITY_TYPE.getKey(entityType));
        }
        catch (final Exception var4) {
            NaturalSpawner.LOGGER.warn("Failed to create mob", var4);
            ServerInternalException.reportInternalException(var4);
        }
        return null;
    }
    
    private static boolean isValidPositionForMob(final ServerLevel level, final Mob mob, final double distance) {
        return (distance <= mob.getType().getCategory().getDespawnDistance() * mob.getType().getCategory().getDespawnDistance() || !mob.removeWhenFarAway(distance)) && mob.checkSpawnRules(level, EntitySpawnReason.NATURAL) && mob.checkSpawnObstruction(level);
    }
    
    private static Optional<MobSpawnSettings.SpawnerData> getRandomSpawnMobAt(final ServerLevel level, final StructureManager structureManager, final ChunkGenerator generator, final MobCategory category, final RandomSource random, final BlockPos pos) {
        final Holder<Biome> biome = level.getBiome(pos);
        return (category == MobCategory.WATER_AMBIENT && biome.is(BiomeTags.REDUCED_WATER_AMBIENT_SPAWNS) && random.nextFloat() < 0.98f) ? Optional.empty() : mobsAt(level, structureManager, generator, category, pos, biome).getRandom(random);
    }
    
    private static boolean canSpawnMobAt(final ServerLevel level, final StructureManager structureManager, final ChunkGenerator generator, final MobCategory category, final MobSpawnSettings.SpawnerData data, final BlockPos pos) {
        return mobsAt(level, structureManager, generator, category, pos, null).contains(data);
    }
    
    private static WeightedList<MobSpawnSettings.SpawnerData> mobsAt(final ServerLevel level, final StructureManager structureManager, final ChunkGenerator generator, final MobCategory category, final BlockPos pos, final Holder<Biome> biome) {
        return isInNetherFortressBounds(pos, level, category, structureManager) ? NetherFortressStructure.FORTRESS_ENEMIES : generator.getMobsAt((biome != null) ? biome : level.getBiome(pos), structureManager, category, pos);
    }
    
    public static boolean isInNetherFortressBounds(final BlockPos pos, final ServerLevel level, final MobCategory category, final StructureManager structureManager) {
        if (category != MobCategory.MONSTER || level.dimension() != Level.NETHER) {
            return false;
        }
        final BlockState blockState = level.getBlockStateIfLoaded(pos.below());
        if (blockState == null || !blockState.is(Blocks.NETHER_BRICKS)) {
            return false;
        }
        final Structure structure = structureManager.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Structure>>)Registries.STRUCTURE).getValue(BuiltinStructures.FORTRESS);
        return structure != null && structureManager.getStructureAt(pos, structure).isValid();
    }
    
    private static BlockPos getRandomPosWithin(final Level level, final LevelChunk chunk) {
        final int i = chunk.minBlockX + level.random.nextInt(16);
        final int i2 = chunk.minBlockZ + level.random.nextInt(16);
        final int minY = level.getMinY();
        return new BlockPos(i, level.random.nextInt(chunk.getHeight(Heightmap.Types.WORLD_SURFACE, i, i2) + 1 - minY + 1) + minY, i2);
    }
    
    public static boolean isValidEmptySpawnBlock(final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluidState, final EntityType<?> entityType) {
        return !state.isCollisionShapeFullBlock(level, pos) && !state.isSignalSource() && fluidState.isEmpty() && !state.is(BlockTags.PREVENT_MOB_SPAWNING_INSIDE) && !entityType.isBlockDangerous(state);
    }
    
    public static void spawnMobsForChunkGeneration(final ServerLevelAccessor level, final Holder<Biome> biome, final ChunkPos chunkPos, final RandomSource random) {
        final MobSpawnSettings mobSettings = biome.value().getMobSettings();
        final WeightedList<MobSpawnSettings.SpawnerData> mobs = mobSettings.getMobs(MobCategory.CREATURE);
        if (!mobs.isEmpty() && level.getLevel().getGameRules().get(GameRules.SPAWN_MOBS)) {
            final int minBlockX = chunkPos.getMinBlockX();
            final int minBlockZ = chunkPos.getMinBlockZ();
            while (random.nextFloat() < mobSettings.getCreatureProbability()) {
                final Optional<MobSpawnSettings.SpawnerData> random2 = mobs.getRandom(random);
                if (!random2.isEmpty()) {
                    final MobSpawnSettings.SpawnerData spawnerData = random2.get();
                    final int i = spawnerData.minCount() + random.nextInt(1 + spawnerData.maxCount() - spawnerData.minCount());
                    SpawnGroupData spawnGroupData = null;
                    int i2 = minBlockX + random.nextInt(16);
                    int i3 = minBlockZ + random.nextInt(16);
                    final int i4 = i2;
                    final int i5 = i3;
                    for (int i6 = 0; i6 < i; ++i6) {
                        boolean flag = false;
                        for (int i7 = 0; !flag && i7 < 4; ++i7) {
                            final BlockPos topNonCollidingPos = getTopNonCollidingPos(level, spawnerData.type(), i2, i3);
                            if (spawnerData.type().canSummon() && SpawnPlacements.isSpawnPositionOk(spawnerData.type(), level, topNonCollidingPos)) {
                                final float width = spawnerData.type().getWidth();
                                final double d = Mth.clamp(i2, minBlockX + (double)width, minBlockX + 16.0 - width);
                                final double d2 = Mth.clamp(i3, minBlockZ + (double)width, minBlockZ + 16.0 - width);
                                if (!level.noCollision(spawnerData.type().getSpawnAABB(d, topNonCollidingPos.getY(), d2))) {
                                    continue;
                                }
                                if (!SpawnPlacements.checkSpawnRules(spawnerData.type(), level, EntitySpawnReason.CHUNK_GENERATION, BlockPos.containing(d, topNonCollidingPos.getY(), d2), level.getRandom())) {
                                    continue;
                                }
                                Entity entity;
                                try {
                                    entity = (Entity)spawnerData.type().create(level.getLevel(), EntitySpawnReason.NATURAL);
                                }
                                catch (final Exception var27) {
                                    NaturalSpawner.LOGGER.warn("Failed to create mob", var27);
                                    ServerInternalException.reportInternalException(var27);
                                    continue;
                                }
                                if (entity == null) {
                                    continue;
                                }
                                entity.snapTo(d, topNonCollidingPos.getY(), d2, random.nextFloat() * 360.0f, 0.0f);
                                if (entity instanceof final Mob mob) {
                                    if (mob.checkSpawnRules(level, EntitySpawnReason.CHUNK_GENERATION) && mob.checkSpawnObstruction(level)) {
                                        spawnGroupData = mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.CHUNK_GENERATION, spawnGroupData);
                                        level.addFreshEntityWithPassengers(mob, CreatureSpawnEvent.SpawnReason.CHUNK_GEN);
                                        flag = true;
                                    }
                                }
                            }
                            for (i2 += random.nextInt(5) - random.nextInt(5), i3 += random.nextInt(5) - random.nextInt(5); i2 < minBlockX || i2 >= minBlockX + 16 || i3 < minBlockZ || i3 >= minBlockZ + 16; i2 = i4 + random.nextInt(5) - random.nextInt(5), i3 = i5 + random.nextInt(5) - random.nextInt(5)) {}
                        }
                    }
                }
            }
        }
    }
    
    private static BlockPos getTopNonCollidingPos(final LevelReader level, final EntityType<?> entityType, final int x, final int z) {
        final int height = level.getHeight(SpawnPlacements.getHeightmapType(entityType), x, z);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(x, height, z);
        if (level.dimensionType().hasCeiling()) {
            do {
                mutableBlockPos.move(Direction.DOWN);
            } while (!level.getBlockState(mutableBlockPos).isAir());
            do {
                mutableBlockPos.move(Direction.DOWN);
            } while (level.getBlockState(mutableBlockPos).isAir() && mutableBlockPos.getY() > level.getMinY());
        }
        return SpawnPlacements.getPlacementType(entityType).adjustSpawnPosition(level, mutableBlockPos.immutable());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        INSCRIBED_SQUARE_SPAWN_DISTANCE_CHUNK = Mth.floor(8.0f / Mth.SQRT_OF_TWO);
        MAGIC_NUMBER = (int)Math.pow(17.0, 2.0);
        SPAWNING_CATEGORIES = Stream.of(MobCategory.values()).filter(category -> category != MobCategory.MISC).toArray(MobCategory[]::new);
    }
    
    private enum PreSpawnStatus
    {
        FAIL, 
        SUCCESS, 
        CANCELLED, 
        ABORT;
    }
    
    public static class SpawnState
    {
        private final int spawnableChunkCount;
        private final Object2IntOpenHashMap<MobCategory> mobCategoryCounts;
        private final PotentialCalculator spawnPotential;
        private final Object2IntMap<MobCategory> unmodifiableMobCategoryCounts;
        private final LocalMobCapCalculator localMobCapCalculator;
        private BlockPos lastCheckedPos;
        private EntityType<?> lastCheckedType;
        private double lastCharge;
        public final Long2ObjectOpenHashMap<int[]> chunkCap;
        
        SpawnState(final int spawnableChunkCount, final Object2IntOpenHashMap<MobCategory> mobCategoryCounts, final PotentialCalculator spawnPotential, final LocalMobCapCalculator localMobCapCalculator) {
            this.spawnableChunkCount = spawnableChunkCount;
            this.mobCategoryCounts = mobCategoryCounts;
            this.spawnPotential = spawnPotential;
            this.localMobCapCalculator = localMobCapCalculator;
            this.unmodifiableMobCategoryCounts = Object2IntMaps.unmodifiable((Object2IntMap<? extends MobCategory>)mobCategoryCounts);
            this.chunkCap = new Long2ObjectOpenHashMap<int[]>();
        }
        
        SpawnState(final int spawnableChunkCount, final Object2IntOpenHashMap<MobCategory> mobCategoryCounts, final PotentialCalculator spawnPotential, final LocalMobCapCalculator localMobCapCalculator, final Long2ObjectOpenHashMap<int[]> playerCap) {
            this.spawnableChunkCount = spawnableChunkCount;
            this.mobCategoryCounts = mobCategoryCounts;
            this.spawnPotential = spawnPotential;
            this.localMobCapCalculator = localMobCapCalculator;
            this.unmodifiableMobCategoryCounts = Object2IntMaps.unmodifiable((Object2IntMap<? extends MobCategory>)mobCategoryCounts);
            this.chunkCap = playerCap;
        }
        
        public void applyPerPlayerMobCount(final ServerLevel level) {
            if (this.chunkCap.isEmpty()) {
                return;
            }
            final ObjectIterator<Long2ObjectMap.Entry<int[]>> iterator = this.chunkCap.long2ObjectEntrySet().fastIterator();
            final NearbyPlayers nearbyPlayers = level.moonrise$getNearbyPlayers();
            while (iterator.hasNext()) {
                final Long2ObjectMap.Entry<int[]> entry = iterator.next();
                final long chunk = entry.getLongKey();
                final int[] cap = entry.getValue();
                final ReferenceList<ServerPlayer> players = nearbyPlayers.getPlayersByChunk(ChunkPos.getX(chunk), ChunkPos.getZ(chunk), NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
                if (players == null) {
                    continue;
                }
                final int playersSize = players.size();
                final ServerPlayer[] playersRawDataUnchecked = players.getRawDataUnchecked();
                for (int i = 0; i < playersSize; ++i) {
                    final int[] p = playersRawDataUnchecked[i].mobCounts;
                    for (int j = 0; j < ServerPlayer.MOBCATEGORY_TOTAL_ENUMS; ++j) {
                        final int[] array = p;
                        final int n = j;
                        array[n] += cap[j];
                    }
                }
            }
        }
        
        private boolean canSpawn(final EntityType<?> entityType, final BlockPos pos, final ChunkAccess chunk) {
            this.lastCheckedPos = pos;
            this.lastCheckedType = entityType;
            final MobSpawnSettings.MobSpawnCost mobSpawnCost = NaturalSpawner.getRoughBiome(pos, chunk).getMobSettings().getMobSpawnCost(entityType);
            if (mobSpawnCost == null) {
                this.lastCharge = 0.0;
                return true;
            }
            final double charge = mobSpawnCost.charge();
            this.lastCharge = charge;
            final double potentialEnergyChange = this.spawnPotential.getPotentialEnergyChange(pos, charge);
            return potentialEnergyChange <= mobSpawnCost.energyBudget();
        }
        
        private void afterSpawn(final Mob mob, final ChunkAccess chunk) {
            final EntityType<?> type = mob.getType();
            final BlockPos blockPos = mob.blockPosition();
            double d;
            if (blockPos.equals(this.lastCheckedPos) && type == this.lastCheckedType) {
                d = this.lastCharge;
            }
            else {
                final MobSpawnSettings.MobSpawnCost mobSpawnCost = NaturalSpawner.getRoughBiome(blockPos, chunk).getMobSettings().getMobSpawnCost(type);
                if (mobSpawnCost != null) {
                    d = mobSpawnCost.charge();
                }
                else {
                    d = 0.0;
                }
            }
            this.spawnPotential.addCharge(blockPos, d);
            final MobCategory category = type.getCategory();
            this.mobCategoryCounts.addTo(category, 1);
            if (this.localMobCapCalculator != null) {
                this.localMobCapCalculator.addMob(new ChunkPos(blockPos), category);
            }
        }
        
        public int getSpawnableChunkCount() {
            return this.spawnableChunkCount;
        }
        
        public Object2IntMap<MobCategory> getMobCategoryCounts() {
            return this.unmodifiableMobCategoryCounts;
        }
        
        boolean canSpawnForCategoryGlobal(final MobCategory category, final int limit) {
            final int i = limit * this.spawnableChunkCount / NaturalSpawner.MAGIC_NUMBER;
            return this.mobCategoryCounts.getInt(category) < i;
        }
        
        boolean canSpawnForCategoryLocal(final MobCategory category, final ChunkPos chunkPos) {
            return this.localMobCapCalculator.canSpawn(category, chunkPos) || SharedConstants.DEBUG_IGNORE_LOCAL_MOB_CAP;
        }
    }
    
    @FunctionalInterface
    public interface ChunkGetter
    {
        void query(final long p0, final Consumer<LevelChunk> p1);
    }
    
    @FunctionalInterface
    public interface SpawnPredicate
    {
        boolean test(final EntityType<?> p0, final BlockPos p1, final ChunkAccess p2);
    }
    
    @FunctionalInterface
    public interface AfterSpawnCallback
    {
        void run(final Mob p0, final ChunkAccess p1);
    }
}
