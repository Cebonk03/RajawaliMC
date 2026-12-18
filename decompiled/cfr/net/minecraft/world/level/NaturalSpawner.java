/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;
import com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent;
import com.destroystokyo.paper.exception.ServerInternalException;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.PotentialCalculator;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.NetherFortressStructure;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.craftbukkit.util.CraftSpawnCategory;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.SpawnCategory;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class NaturalSpawner {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MIN_SPAWN_DISTANCE = 24;
    public static final int SPAWN_DISTANCE_CHUNK = 8;
    public static final int SPAWN_DISTANCE_BLOCK = 128;
    public static final int INSCRIBED_SQUARE_SPAWN_DISTANCE_CHUNK = Mth.floor(8.0f / Mth.SQRT_OF_TWO);
    static final int MAGIC_NUMBER = (int)Math.pow(17.0, 2.0);
    public static final MobCategory[] SPAWNING_CATEGORIES = (MobCategory[])Stream.of(MobCategory.values()).filter(category -> category != MobCategory.MISC).toArray(MobCategory[]::new);
    private static transient /* synthetic */ String YgXuFzxTvy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NaturalSpawner() {
    }

    public static SpawnState createState(int spawnableChunkCount, Entity[] entities, ChunkGetter chunkGetter, LocalMobCapCalculator calculator, boolean countMobs) {
        PotentialCalculator potentialCalculator = new PotentialCalculator();
        Object2IntOpenHashMap<MobCategory> map = new Object2IntOpenHashMap<MobCategory>();
        for (Entity entity : entities) {
            MobCategory category;
            Mob mob;
            if (entity instanceof Mob && ((mob = (Mob)entity).isPersistenceRequired() || mob.requiresCustomPersistence()) || (category = entity.getType().getCategory()) == MobCategory.MISC || !entity.level().paperConfig().entities.spawning.countAllMobsForSpawning && entity.spawnReason != CreatureSpawnEvent.SpawnReason.NATURAL && entity.spawnReason != CreatureSpawnEvent.SpawnReason.CHUNK_GEN) continue;
            BlockPos blockPos = entity.blockPosition();
            chunkGetter.query(ChunkPos.asLong(blockPos), chunk -> {
                MobSpawnSettings.MobSpawnCost mobSpawnCost = NaturalSpawner.getRoughBiome(blockPos, chunk).getMobSettings().getMobSpawnCost(entity.getType());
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
            });
        }
        return new SpawnState(spawnableChunkCount, map, potentialCalculator, calculator);
    }

    public static SpawnState createState(int spawnableChunkCount, Entity[] entities, ServerLevel level) {
        PotentialCalculator potentialCalculator = new PotentialCalculator();
        Object2IntOpenHashMap<MobCategory> map = new Object2IntOpenHashMap<MobCategory>();
        Long2ObjectOpenHashMap<int[]> chunkCap = new Long2ObjectOpenHashMap<int[]>();
        boolean countAllMobsForSpawning = level.paperConfig().entities.spawning.countAllMobsForSpawning;
        for (Entity entity : entities) {
            LevelChunk chunk;
            MobCategory category;
            Mob mob;
            if (entity instanceof Mob && ((mob = (Mob)entity).isPersistenceRequired() || mob.requiresCustomPersistence()) || (category = entity.getType().getCategory()) == MobCategory.MISC || !countAllMobsForSpawning && entity.spawnReason != CreatureSpawnEvent.SpawnReason.NATURAL && entity.spawnReason != CreatureSpawnEvent.SpawnReason.CHUNK_GEN || (chunk = level.chunkSource.fullChunks.get(entity.chunkPosition().longKey)) == null) continue;
            MobSpawnSettings.MobSpawnCost mobSpawnCost = NaturalSpawner.getRoughBiome(entity.blockPosition(), chunk).getMobSettings().getMobSpawnCost(entity.getType());
            if (mobSpawnCost != null) {
                potentialCalculator.addCharge(entity.blockPosition(), mobSpawnCost.charge());
            }
            map.addTo(category, 1);
            int index = entity.getType().getCategory().ordinal();
            int[] nArray = chunkCap.computeIfAbsent(chunk.coordinateKey, k -> new int[ServerPlayer.MOBCATEGORY_TOTAL_ENUMS]);
            int n = index;
            nArray[n] = nArray[n] + 1;
        }
        return new SpawnState(spawnableChunkCount, map, potentialCalculator, null, chunkCap);
    }

    static Biome getRoughBiome(BlockPos pos, ChunkAccess chunk) {
        return chunk.getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ())).value();
    }

    public static List<MobCategory> getFilteredSpawningCategories(SpawnState spawnState, boolean spawnFriendlies, boolean spawnEnemies, boolean spawnPassives, ServerLevel level) {
        LevelData worlddata = level.getLevelData();
        ArrayList<MobCategory> list = new ArrayList<MobCategory>(SPAWNING_CATEGORIES.length);
        for (MobCategory mobCategory : SPAWNING_CATEGORIES) {
            boolean spawnThisTick = true;
            int limit = mobCategory.getMaxInstancesPerChunk();
            SpawnCategory spawnCategory = CraftSpawnCategory.toBukkit(mobCategory);
            if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                spawnThisTick = level.ticksPerSpawnCategory[spawnCategory.ordinal()] != 0L && worlddata.getGameTime() % level.ticksPerSpawnCategory[spawnCategory.ordinal()] == 0L;
                limit = level.getWorld().getSpawnLimit(spawnCategory);
            }
            if (!spawnThisTick || limit == 0 || !spawnFriendlies && mobCategory.isFriendly() || !spawnEnemies && !mobCategory.isFriendly() || !spawnPassives && mobCategory.isPersistent() || !level.paperConfig().entities.spawning.perPlayerMobSpawns && !spawnState.canSpawnForCategoryGlobal(mobCategory, limit)) continue;
            list.add(mobCategory);
        }
        return list;
    }

    public static void spawnForChunk(ServerLevel level, LevelChunk chunk, SpawnState spawnState, List<MobCategory> categories) {
        boolean perPlayerMobSpawns = level.paperConfig().entities.spawning.perPlayerMobSpawns;
        ReferenceList<ServerPlayer> inRange = !perPlayerMobSpawns ? null : level.moonrise$getNearbyPlayers().getPlayers(chunk.getPos(), NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
        for (MobCategory mobCategory : categories) {
            boolean canSpawn;
            int maxSpawns = Integer.MAX_VALUE;
            if (perPlayerMobSpawns) {
                int limit = mobCategory.getMaxInstancesPerChunk();
                SpawnCategory spawnCategory = CraftSpawnCategory.toBukkit(mobCategory);
                if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                    limit = level.getWorld().getSpawnLimit(spawnCategory);
                }
                int minDiff = Integer.MAX_VALUE;
                if (inRange != null) {
                    ServerPlayer[] backingSet = inRange.getRawDataUnchecked();
                    int len = inRange.size();
                    for (int k = 0; k < len; ++k) {
                        minDiff = Math.min(limit - level.getChunkSource().chunkMap.getMobCountNear(backingSet[k], mobCategory), minDiff);
                    }
                }
                maxSpawns = minDiff == Integer.MAX_VALUE ? 0 : minDiff;
                canSpawn = maxSpawns > 0;
            } else {
                canSpawn = spawnState.canSpawnForCategoryLocal(mobCategory, chunk.getPos());
            }
            if (!canSpawn) continue;
            NaturalSpawner.spawnCategoryForChunk(mobCategory, level, chunk, spawnState::canSpawn, spawnState::afterSpawn, maxSpawns, level.paperConfig().entities.spawning.perPlayerMobSpawns ? level.getChunkSource().chunkMap::updatePlayerMobTypeMap : null);
        }
    }

    public static int globalLimitForCategory(ServerLevel level, MobCategory category, int spawnableChunkCount) {
        int categoryLimit = level.getWorld().getSpawnLimitUnsafe(CraftSpawnCategory.toBukkit(category));
        if (categoryLimit < 1) {
            return categoryLimit;
        }
        return categoryLimit * spawnableChunkCount / MAGIC_NUMBER;
    }

    public static void spawnCategoryForChunk(MobCategory category, ServerLevel level, LevelChunk chunk, SpawnPredicate filter, AfterSpawnCallback callback) {
        NaturalSpawner.spawnCategoryForChunk(category, level, chunk, filter, callback, Integer.MAX_VALUE, null);
    }

    public static void spawnCategoryForChunk(MobCategory category, ServerLevel level, LevelChunk chunk, SpawnPredicate filter, AfterSpawnCallback callback, int maxSpawns, Consumer<Entity> trackEntity) {
        BlockPos randomPosWithin = NaturalSpawner.getRandomPosWithin(level, chunk);
        if (randomPosWithin.getY() >= level.getMinY() + 1) {
            NaturalSpawner.spawnCategoryForPosition(category, level, chunk, randomPosWithin, filter, callback, maxSpawns, trackEntity);
        }
    }

    @VisibleForDebug
    public static void spawnCategoryForPosition(MobCategory category, ServerLevel level, BlockPos pos) {
        NaturalSpawner.spawnCategoryForPosition(category, level, level.getChunk(pos), pos, (entityType, spawnPos, chunk) -> true, (mob, chunk) -> {});
    }

    public static void spawnCategoryForPosition(MobCategory category, ServerLevel level, ChunkAccess chunk, BlockPos pos, SpawnPredicate filter, AfterSpawnCallback callback) {
        NaturalSpawner.spawnCategoryForPosition(category, level, chunk, pos, filter, callback, Integer.MAX_VALUE, null);
    }

    public static void spawnCategoryForPosition(MobCategory category, ServerLevel level, ChunkAccess chunk, BlockPos pos, SpawnPredicate filter, AfterSpawnCallback callback, int maxSpawns, @Nullable Consumer<Entity> trackEntity) {
        if (!(chunk instanceof LevelChunk)) {
            return;
        }
        LevelChunk levelChunk = (LevelChunk)chunk;
        StructureManager structureManager = level.structureManager();
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        int x = pos.getX();
        int z = pos.getZ();
        int y = pos.getY();
        if (!level.getWorldBorder().isWithinBounds(x, z)) {
            return;
        }
        BlockState blockState = levelChunk.getBlockStateFinal(x, y, z);
        if (blockState != null && !blockState.isRedstoneConductor(chunk, pos)) {
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            int i = 0;
            block0: for (int i1 = 0; i1 < 3; ++i1) {
                int i2 = 6;
                MobSpawnSettings.SpawnerData spawnerData = null;
                SpawnGroupData spawnGroupData = null;
                int ceil = Mth.ceil(level.random.nextFloat() * 4.0f);
                int i3 = 0;
                for (int i4 = 0; i4 < ceil; ++i4) {
                    PreSpawnStatus doSpawning;
                    mutableBlockPos.set(x += level.random.nextInt(6) - level.random.nextInt(6), y, z += level.random.nextInt(6) - level.random.nextInt(6));
                    double d = (double)x + 0.5;
                    double d1 = (double)z + 0.5;
                    Player nearestPlayer = level.getNearestPlayer(d, (double)y, d1, -1.0, false);
                    if (nearestPlayer == null) continue;
                    double d2 = nearestPlayer.distanceToSqr(d, y, d1);
                    if (!level.isLoadedAndInBounds(mutableBlockPos) || !NaturalSpawner.isRightDistanceToPlayerAndSpawnPoint(level, chunk, mutableBlockPos, d2)) continue;
                    if (spawnerData == null) {
                        Optional<MobSpawnSettings.SpawnerData> randomSpawnMobAt = NaturalSpawner.getRandomSpawnMobAt(level, structureManager, generator, category, level.random, mutableBlockPos);
                        if (randomSpawnMobAt.isEmpty()) continue block0;
                        spawnerData = randomSpawnMobAt.get();
                        ceil = spawnerData.minCount() + level.random.nextInt(1 + spawnerData.maxCount() - spawnerData.minCount());
                    }
                    if ((doSpawning = NaturalSpawner.isValidSpawnPostitionForType(level, category, structureManager, generator, spawnerData, mutableBlockPos, d2)) == PreSpawnStatus.ABORT || doSpawning == PreSpawnStatus.CANCELLED) {
                        level.getChunkSource().chunkMap.updateFailurePlayerMobTypeMap(mutableBlockPos.getX() >> 4, mutableBlockPos.getZ() >> 4, category);
                    }
                    if (doSpawning == PreSpawnStatus.ABORT) {
                        return;
                    }
                    if (doSpawning != PreSpawnStatus.SUCCESS || !filter.test(spawnerData.type(), mutableBlockPos, chunk)) continue;
                    Mob mobForSpawn = NaturalSpawner.getMobForSpawn(level, spawnerData.type());
                    if (mobForSpawn == null) {
                        return;
                    }
                    mobForSpawn.snapTo(d, y, d1, level.random.nextFloat() * 360.0f, 0.0f);
                    if (!NaturalSpawner.isValidPositionForMob(level, mobForSpawn, d2)) continue;
                    spawnGroupData = mobForSpawn.finalizeSpawn(level, level.getCurrentDifficultyAt(mobForSpawn.blockPosition()), EntitySpawnReason.NATURAL, spawnGroupData);
                    level.addFreshEntityWithPassengers(mobForSpawn, mobForSpawn instanceof Ocelot && !((Ageable)((Object)mobForSpawn.getBukkitEntity())).isAdult() ? CreatureSpawnEvent.SpawnReason.OCELOT_BABY : CreatureSpawnEvent.SpawnReason.NATURAL);
                    if (!mobForSpawn.isRemoved()) {
                        ++i;
                        ++i3;
                        callback.run(mobForSpawn, chunk);
                        if (trackEntity != null) {
                            trackEntity.accept(mobForSpawn);
                        }
                    }
                    if (i >= mobForSpawn.getMaxSpawnClusterSize() || i >= maxSpawns) {
                        return;
                    }
                    if (mobForSpawn.isMaxGroupSizeReached(i3)) continue block0;
                }
            }
        }
    }

    private static boolean isRightDistanceToPlayerAndSpawnPoint(ServerLevel level, ChunkAccess chunk, BlockPos.MutableBlockPos pos, double distance) {
        if (distance <= 576.0) {
            return false;
        }
        LevelData.RespawnData respawnData = level.getRespawnData();
        if (respawnData.dimension() == level.dimension() && respawnData.pos().closerToCenterThan(new Vec3((double)pos.getX() + 0.5, pos.getY(), (double)pos.getZ() + 0.5), 24.0)) {
            return false;
        }
        ChunkPos chunkPos = new ChunkPos(pos);
        return Objects.equals(chunkPos, chunk.getPos()) || level.canSpawnEntitiesInChunk(chunkPos);
    }

    private static PreSpawnStatus isValidSpawnPostitionForType(ServerLevel level, MobCategory category, StructureManager structureManager, ChunkGenerator generator, MobSpawnSettings.SpawnerData data, BlockPos.MutableBlockPos pos, double distance) {
        PreCreatureSpawnEvent event;
        EntityType<?> entityType = data.type();
        if (PreCreatureSpawnEvent.getHandlerList().getRegisteredListeners().length > 0 && !(event = new PreCreatureSpawnEvent(CraftLocation.toBukkit((Vec3i)pos, (Level)level), CraftEntityType.minecraftToBukkit(entityType), CreatureSpawnEvent.SpawnReason.NATURAL)).callEvent()) {
            if (event.shouldAbortSpawn()) {
                return PreSpawnStatus.ABORT;
            }
            return PreSpawnStatus.CANCELLED;
        }
        boolean success = !(entityType.getCategory() == MobCategory.MISC || !entityType.canSpawnFarFromPlayer() && distance > (double)(entityType.getCategory().getDespawnDistance() * entityType.getCategory().getDespawnDistance()) || !entityType.canSummon() || !NaturalSpawner.canSpawnMobAt(level, structureManager, generator, category, data, pos) || !SpawnPlacements.isSpawnPositionOk(entityType, level, pos) || !SpawnPlacements.checkSpawnRules(entityType, level, EntitySpawnReason.NATURAL, pos, level.random) || !level.noCollision(entityType.getSpawnAABB((double)pos.getX() + 0.5, pos.getY(), (double)pos.getZ() + 0.5)));
        return success ? PreSpawnStatus.SUCCESS : PreSpawnStatus.FAIL;
    }

    private static @Nullable Mob getMobForSpawn(ServerLevel level, EntityType<?> entityType) {
        try {
            Object obj = entityType.create(level, EntitySpawnReason.NATURAL);
            if (obj instanceof Mob) {
                Mob mob = (Mob)obj;
                return mob;
            }
            LOGGER.warn("Can't spawn entity of type: {}", (Object)BuiltInRegistries.ENTITY_TYPE.getKey(entityType));
        }
        catch (Exception var4) {
            LOGGER.warn("Failed to create mob", var4);
            ServerInternalException.reportInternalException(var4);
        }
        return null;
    }

    private static boolean isValidPositionForMob(ServerLevel level, Mob mob, double distance) {
        return !(distance > (double)(mob.getType().getCategory().getDespawnDistance() * mob.getType().getCategory().getDespawnDistance()) && mob.removeWhenFarAway(distance) || !mob.checkSpawnRules(level, EntitySpawnReason.NATURAL) || !mob.checkSpawnObstruction(level));
    }

    private static Optional<MobSpawnSettings.SpawnerData> getRandomSpawnMobAt(ServerLevel level, StructureManager structureManager, ChunkGenerator generator, MobCategory category, RandomSource random, BlockPos pos) {
        Holder<Biome> biome = level.getBiome(pos);
        return category == MobCategory.WATER_AMBIENT && biome.is(BiomeTags.REDUCED_WATER_AMBIENT_SPAWNS) && random.nextFloat() < 0.98f ? Optional.empty() : NaturalSpawner.mobsAt(level, structureManager, generator, category, pos, biome).getRandom(random);
    }

    private static boolean canSpawnMobAt(ServerLevel level, StructureManager structureManager, ChunkGenerator generator, MobCategory category, MobSpawnSettings.SpawnerData data, BlockPos pos) {
        return NaturalSpawner.mobsAt(level, structureManager, generator, category, pos, null).contains(data);
    }

    private static WeightedList<MobSpawnSettings.SpawnerData> mobsAt(ServerLevel level, StructureManager structureManager, ChunkGenerator generator, MobCategory category, BlockPos pos, @Nullable Holder<Biome> biome) {
        return NaturalSpawner.isInNetherFortressBounds(pos, level, category, structureManager) ? NetherFortressStructure.FORTRESS_ENEMIES : generator.getMobsAt(biome != null ? biome : level.getBiome(pos), structureManager, category, pos);
    }

    public static boolean isInNetherFortressBounds(BlockPos pos, ServerLevel level, MobCategory category, StructureManager structureManager) {
        if (category == MobCategory.MONSTER && level.dimension() == Level.NETHER) {
            BlockState blockState = level.getBlockStateIfLoaded(pos.below());
            if (blockState == null || !blockState.is(Blocks.NETHER_BRICKS)) {
                return false;
            }
            Structure structure = structureManager.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(BuiltinStructures.FORTRESS);
            return structure != null && structureManager.getStructureAt(pos, structure).isValid();
        }
        return false;
    }

    private static BlockPos getRandomPosWithin(Level level, LevelChunk chunk) {
        int i = chunk.minBlockX + level.random.nextInt(16);
        int i1 = chunk.minBlockZ + level.random.nextInt(16);
        int minY = level.getMinY();
        return new BlockPos(i, level.random.nextInt(chunk.getHeight(Heightmap.Types.WORLD_SURFACE, i, i1) + 1 - minY + 1) + minY, i1);
    }

    public static boolean isValidEmptySpawnBlock(BlockGetter level, BlockPos pos, BlockState state, FluidState fluidState, EntityType<?> entityType) {
        return !state.isCollisionShapeFullBlock(level, pos) && !state.isSignalSource() && fluidState.isEmpty() && !state.is(BlockTags.PREVENT_MOB_SPAWNING_INSIDE) && !entityType.isBlockDangerous(state);
    }

    public static void spawnMobsForChunkGeneration(ServerLevelAccessor level, Holder<Biome> biome, ChunkPos chunkPos, RandomSource random) {
        MobSpawnSettings mobSettings = biome.value().getMobSettings();
        WeightedList<MobSpawnSettings.SpawnerData> mobs = mobSettings.getMobs(MobCategory.CREATURE);
        if (!mobs.isEmpty() && level.getLevel().getGameRules().get(GameRules.SPAWN_MOBS).booleanValue()) {
            int minBlockX = chunkPos.getMinBlockX();
            int minBlockZ = chunkPos.getMinBlockZ();
            while (random.nextFloat() < mobSettings.getCreatureProbability()) {
                Optional<MobSpawnSettings.SpawnerData> random1 = mobs.getRandom(random);
                if (random1.isEmpty()) continue;
                MobSpawnSettings.SpawnerData spawnerData = random1.get();
                int i = spawnerData.minCount() + random.nextInt(1 + spawnerData.maxCount() - spawnerData.minCount());
                SpawnGroupData spawnGroupData = null;
                int i1 = minBlockX + random.nextInt(16);
                int i2 = minBlockZ + random.nextInt(16);
                int i3 = i1;
                int i4 = i2;
                for (int i5 = 0; i5 < i; ++i5) {
                    boolean flag = false;
                    for (int i6 = 0; !flag && i6 < 4; ++i6) {
                        BlockPos topNonCollidingPos = NaturalSpawner.getTopNonCollidingPos(level, spawnerData.type(), i1, i2);
                        if (spawnerData.type().canSummon() && SpawnPlacements.isSpawnPositionOk(spawnerData.type(), level, topNonCollidingPos)) {
                            Mob mob;
                            Object entity;
                            float width = spawnerData.type().getWidth();
                            double d = Mth.clamp((double)i1, (double)minBlockX + (double)width, (double)minBlockX + 16.0 - (double)width);
                            double d1 = Mth.clamp((double)i2, (double)minBlockZ + (double)width, (double)minBlockZ + 16.0 - (double)width);
                            if (!level.noCollision(spawnerData.type().getSpawnAABB(d, topNonCollidingPos.getY(), d1)) || !SpawnPlacements.checkSpawnRules(spawnerData.type(), level, EntitySpawnReason.CHUNK_GENERATION, BlockPos.containing(d, topNonCollidingPos.getY(), d1), level.getRandom())) continue;
                            try {
                                entity = spawnerData.type().create(level.getLevel(), EntitySpawnReason.NATURAL);
                            }
                            catch (Exception var27) {
                                LOGGER.warn("Failed to create mob", var27);
                                ServerInternalException.reportInternalException(var27);
                                continue;
                            }
                            if (entity == null) continue;
                            ((Entity)entity).snapTo(d, topNonCollidingPos.getY(), d1, random.nextFloat() * 360.0f, 0.0f);
                            if (entity instanceof Mob && (mob = (Mob)entity).checkSpawnRules(level, EntitySpawnReason.CHUNK_GENERATION) && mob.checkSpawnObstruction(level)) {
                                spawnGroupData = mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.CHUNK_GENERATION, spawnGroupData);
                                level.addFreshEntityWithPassengers(mob, CreatureSpawnEvent.SpawnReason.CHUNK_GEN);
                                flag = true;
                            }
                        }
                        i1 += random.nextInt(5) - random.nextInt(5);
                        i2 += random.nextInt(5) - random.nextInt(5);
                        while (i1 < minBlockX || i1 >= minBlockX + 16 || i2 < minBlockZ || i2 >= minBlockZ + 16) {
                            i1 = i3 + random.nextInt(5) - random.nextInt(5);
                            i2 = i4 + random.nextInt(5) - random.nextInt(5);
                        }
                    }
                }
            }
        }
    }

    private static BlockPos getTopNonCollidingPos(LevelReader level, EntityType<?> entityType, int x, int z) {
        int height = level.getHeight(SpawnPlacements.getHeightmapType(entityType), x, z);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(x, height, z);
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

    @FunctionalInterface
    public static interface ChunkGetter {
        public void query(long var1, Consumer<LevelChunk> var3);
    }

    public static class SpawnState {
        private final int spawnableChunkCount;
        private final Object2IntOpenHashMap<MobCategory> mobCategoryCounts;
        private final PotentialCalculator spawnPotential;
        private final Object2IntMap<MobCategory> unmodifiableMobCategoryCounts;
        private final LocalMobCapCalculator localMobCapCalculator;
        private @Nullable BlockPos lastCheckedPos;
        private @Nullable EntityType<?> lastCheckedType;
        private double lastCharge;
        public final Long2ObjectOpenHashMap<int[]> chunkCap;
        private static transient /* synthetic */ String BGdCCCkEtm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        SpawnState(int spawnableChunkCount, Object2IntOpenHashMap<MobCategory> mobCategoryCounts, PotentialCalculator spawnPotential, LocalMobCapCalculator localMobCapCalculator) {
            this.spawnableChunkCount = spawnableChunkCount;
            this.mobCategoryCounts = mobCategoryCounts;
            this.spawnPotential = spawnPotential;
            this.localMobCapCalculator = localMobCapCalculator;
            this.unmodifiableMobCategoryCounts = Object2IntMaps.unmodifiable(mobCategoryCounts);
            this.chunkCap = new Long2ObjectOpenHashMap();
        }

        SpawnState(int spawnableChunkCount, Object2IntOpenHashMap<MobCategory> mobCategoryCounts, PotentialCalculator spawnPotential, LocalMobCapCalculator localMobCapCalculator, Long2ObjectOpenHashMap<int[]> playerCap) {
            this.spawnableChunkCount = spawnableChunkCount;
            this.mobCategoryCounts = mobCategoryCounts;
            this.spawnPotential = spawnPotential;
            this.localMobCapCalculator = localMobCapCalculator;
            this.unmodifiableMobCategoryCounts = Object2IntMaps.unmodifiable(mobCategoryCounts);
            this.chunkCap = playerCap;
        }

        public void applyPerPlayerMobCount(ServerLevel level) {
            if (this.chunkCap.isEmpty()) {
                return;
            }
            ObjectIterator iterator = this.chunkCap.long2ObjectEntrySet().fastIterator();
            NearbyPlayers nearbyPlayers = level.moonrise$getNearbyPlayers();
            while (iterator.hasNext()) {
                Long2ObjectMap.Entry entry = (Long2ObjectMap.Entry)iterator.next();
                long chunk = entry.getLongKey();
                int[] cap = (int[])entry.getValue();
                ReferenceList<ServerPlayer> players = nearbyPlayers.getPlayersByChunk(ChunkPos.getX(chunk), ChunkPos.getZ(chunk), NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
                if (players == null) continue;
                int playersSize = players.size();
                ServerPlayer[] playersRawDataUnchecked = players.getRawDataUnchecked();
                for (int i = 0; i < playersSize; ++i) {
                    int[] p = playersRawDataUnchecked[i].mobCounts;
                    for (int j = 0; j < ServerPlayer.MOBCATEGORY_TOTAL_ENUMS; ++j) {
                        int n = j;
                        p[n] = p[n] + cap[j];
                    }
                }
            }
        }

        private boolean canSpawn(EntityType<?> entityType, BlockPos pos, ChunkAccess chunk) {
            double charge;
            this.lastCheckedPos = pos;
            this.lastCheckedType = entityType;
            MobSpawnSettings.MobSpawnCost mobSpawnCost = NaturalSpawner.getRoughBiome(pos, chunk).getMobSettings().getMobSpawnCost(entityType);
            if (mobSpawnCost == null) {
                this.lastCharge = 0.0;
                return true;
            }
            this.lastCharge = charge = mobSpawnCost.charge();
            double potentialEnergyChange = this.spawnPotential.getPotentialEnergyChange(pos, charge);
            return potentialEnergyChange <= mobSpawnCost.energyBudget();
        }

        private void afterSpawn(Mob mob, ChunkAccess chunk) {
            MobSpawnSettings.MobSpawnCost mobSpawnCost;
            EntityType<?> type = mob.getType();
            BlockPos blockPos = mob.blockPosition();
            double d = blockPos.equals(this.lastCheckedPos) && type == this.lastCheckedType ? this.lastCharge : ((mobSpawnCost = NaturalSpawner.getRoughBiome(blockPos, chunk).getMobSettings().getMobSpawnCost(type)) != null ? mobSpawnCost.charge() : 0.0);
            this.spawnPotential.addCharge(blockPos, d);
            MobCategory category = type.getCategory();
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

        boolean canSpawnForCategoryGlobal(MobCategory category, int limit) {
            int i = limit * this.spawnableChunkCount / MAGIC_NUMBER;
            return this.mobCategoryCounts.getInt(category) < i;
        }

        boolean canSpawnForCategoryLocal(MobCategory category, ChunkPos chunkPos) {
            return this.localMobCapCalculator.canSpawn(category, chunkPos) || SharedConstants.DEBUG_IGNORE_LOCAL_MOB_CAP;
        }
    }

    @FunctionalInterface
    public static interface SpawnPredicate {
        public boolean test(EntityType<?> var1, BlockPos var2, ChunkAccess var3);
    }

    @FunctionalInterface
    public static interface AfterSpawnCallback {
        public void run(Mob var1, ChunkAccess var2);
    }

    private static enum PreSpawnStatus {
        FAIL,
        SUCCESS,
        CANCELLED,
        ABORT;

    }
}

