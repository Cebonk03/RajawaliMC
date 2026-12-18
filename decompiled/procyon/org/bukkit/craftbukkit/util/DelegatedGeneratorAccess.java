// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import org.bukkit.event.entity.CreatureSpawnEvent;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityTypeTest;
import java.util.function.Predicate;
import net.minecraft.world.level.ClipBlockStateContext;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.ColorResolver;
import java.util.stream.Stream;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.List;
import net.minecraft.world.phys.AABB;
import java.util.Optional;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.Difficulty;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.TickPriority;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

public abstract class DelegatedGeneratorAccess implements WorldGenLevel
{
    private WorldGenLevel delegate;
    
    public void setDelegate(final WorldGenLevel delegate) {
        this.delegate = delegate;
    }
    
    public WorldGenLevel getDelegate() {
        return this.delegate;
    }
    
    @Override
    public long getSeed() {
        return this.delegate.getSeed();
    }
    
    @Override
    public boolean ensureCanWrite(final BlockPos pos) {
        return this.delegate.ensureCanWrite(pos);
    }
    
    @Override
    public void setCurrentlyGenerating(final Supplier<String> structureName) {
        this.delegate.setCurrentlyGenerating(structureName);
    }
    
    @Override
    public ServerLevel getLevel() {
        return this.delegate.getLevel();
    }
    
    @Override
    public ServerLevel getMinecraftWorld() {
        return this.delegate.getMinecraftWorld();
    }
    
    @Override
    public long nextSubTickCount() {
        return this.delegate.nextSubTickCount();
    }
    
    @Override
    public LevelTickAccess<Block> getBlockTicks() {
        return this.delegate.getBlockTicks();
    }
    
    @Override
    public void scheduleTick(final BlockPos pos, final Block block, final int delay, final TickPriority priority) {
        this.delegate.scheduleTick(pos, block, delay, priority);
    }
    
    @Override
    public void scheduleTick(final BlockPos pos, final Block block, final int delay) {
        this.delegate.scheduleTick(pos, block, delay);
    }
    
    @Override
    public LevelTickAccess<Fluid> getFluidTicks() {
        return this.delegate.getFluidTicks();
    }
    
    @Override
    public void scheduleTick(final BlockPos pos, final Fluid fluid, final int delay, final TickPriority priority) {
        this.delegate.scheduleTick(pos, fluid, delay, priority);
    }
    
    @Override
    public void scheduleTick(final BlockPos pos, final Fluid fluid, final int delay) {
        this.delegate.scheduleTick(pos, fluid, delay);
    }
    
    @Override
    public LevelData getLevelData() {
        return this.delegate.getLevelData();
    }
    
    @Override
    public DifficultyInstance getCurrentDifficultyAt(final BlockPos pos) {
        return this.delegate.getCurrentDifficultyAt(pos);
    }
    
    @Override
    public MinecraftServer getServer() {
        return this.delegate.getServer();
    }
    
    @Override
    public Difficulty getDifficulty() {
        return this.delegate.getDifficulty();
    }
    
    @Override
    public ChunkSource getChunkSource() {
        return this.delegate.getChunkSource();
    }
    
    @Override
    public boolean hasChunk(final int chunkX, final int chunkZ) {
        return this.delegate.hasChunk(chunkX, chunkZ);
    }
    
    @Override
    public RandomSource getRandom() {
        return this.delegate.getRandom();
    }
    
    @Override
    public void updateNeighborsAt(final BlockPos pos, final Block block) {
        this.delegate.updateNeighborsAt(pos, block);
    }
    
    @Override
    public void neighborShapeChanged(final Direction direction, final BlockPos pos, final BlockPos neighborPos, final BlockState neighborState, @Block.UpdateFlags final int flags, final int recursionLeft) {
        this.delegate.neighborShapeChanged(direction, pos, neighborPos, neighborState, flags, recursionLeft);
    }
    
    @Override
    public void playSound(@Nullable final Entity entity, final BlockPos pos, final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
        this.delegate.playSound(entity, pos, sound, source, volume, pitch);
    }
    
    @Override
    public void addParticle(final ParticleOptions parameters, final double x, final double y, final double z, final double velocityX, final double velocityY, final double velocityZ) {
        this.delegate.addParticle(parameters, x, y, z, velocityX, velocityY, velocityZ);
    }
    
    @Override
    public void levelEvent(final Entity entity, final int eventId, final BlockPos pos, final int data) {
        this.delegate.levelEvent(entity, eventId, pos, data);
    }
    
    @Override
    public void levelEvent(final int eventId, final BlockPos pos, final int data) {
        this.delegate.levelEvent(eventId, pos, data);
    }
    
    @Override
    public void gameEvent(final Holder<GameEvent> gameEvent, final Vec3 pos, final GameEvent.Context context) {
        this.delegate.gameEvent(gameEvent, pos, context);
    }
    
    @Override
    public void gameEvent(final Entity entity, final Holder<GameEvent> gameEvent, final Vec3 pos) {
        this.delegate.gameEvent(entity, gameEvent, pos);
    }
    
    @Override
    public void gameEvent(final Entity entity, final Holder<GameEvent> gameEvent, final BlockPos pos) {
        this.delegate.gameEvent(entity, gameEvent, pos);
    }
    
    @Override
    public void gameEvent(final Holder<GameEvent> gameEvent, final BlockPos pos, final GameEvent.Context emitter) {
        this.delegate.gameEvent(gameEvent, pos, emitter);
    }
    
    @Override
    public void gameEvent(final ResourceKey<GameEvent> gameEvent, final BlockPos pos, final GameEvent.Context emitter) {
        this.delegate.gameEvent(gameEvent, pos, emitter);
    }
    
    @Override
    public <T extends BlockEntity> Optional<T> getBlockEntity(final BlockPos pos, final BlockEntityType<T> type) {
        return this.delegate.getBlockEntity(pos, type);
    }
    
    @Override
    public List<VoxelShape> getEntityCollisions(final Entity entity, final AABB box) {
        return this.delegate.getEntityCollisions(entity, box);
    }
    
    @Override
    public boolean isUnobstructed(final Entity except, final VoxelShape shape) {
        return this.delegate.isUnobstructed(except, shape);
    }
    
    @Override
    public BlockPos getHeightmapPos(final Heightmap.Types heightmap, final BlockPos pos) {
        return this.delegate.getHeightmapPos(heightmap, pos);
    }
    
    @Override
    public ChunkAccess getChunk(final int chunkX, final int chunkZ, final ChunkStatus leastStatus, final boolean create) {
        return this.delegate.getChunk(chunkX, chunkZ, leastStatus, create);
    }
    
    @Override
    public int getHeight(final Heightmap.Types heightmap, final int x, final int z) {
        return this.delegate.getHeight(heightmap, x, z);
    }
    
    @Override
    public int getSkyDarken() {
        return this.delegate.getSkyDarken();
    }
    
    @Override
    public BiomeManager getBiomeManager() {
        return this.delegate.getBiomeManager();
    }
    
    @Override
    public Holder<Biome> getBiome(final BlockPos pos) {
        return this.delegate.getBiome(pos);
    }
    
    @Override
    public Stream<BlockState> getBlockStatesIfLoaded(final AABB box) {
        return this.delegate.getBlockStatesIfLoaded(box);
    }
    
    @Override
    public int getBlockTint(final BlockPos pos, final ColorResolver colorResolver) {
        return this.delegate.getBlockTint(pos, colorResolver);
    }
    
    @Override
    public Holder<Biome> getNoiseBiome(final int biomeX, final int biomeY, final int biomeZ) {
        return this.delegate.getNoiseBiome(biomeX, biomeY, biomeZ);
    }
    
    @Override
    public Holder<Biome> getUncachedNoiseBiome(final int biomeX, final int biomeY, final int biomeZ) {
        return this.delegate.getUncachedNoiseBiome(biomeX, biomeY, biomeZ);
    }
    
    @Override
    public boolean isClientSide() {
        return this.delegate.isClientSide();
    }
    
    @Override
    public int getSeaLevel() {
        return this.delegate.getSeaLevel();
    }
    
    @Override
    public DimensionType dimensionType() {
        return this.delegate.dimensionType();
    }
    
    @Override
    public int getMinY() {
        return this.delegate.getMinY();
    }
    
    @Override
    public int getHeight() {
        return this.delegate.getHeight();
    }
    
    @Override
    public boolean isEmptyBlock(final BlockPos pos) {
        return this.delegate.isEmptyBlock(pos);
    }
    
    @Override
    public boolean canSeeSkyFromBelowWater(final BlockPos pos) {
        return this.delegate.canSeeSkyFromBelowWater(pos);
    }
    
    @Override
    public float getPathfindingCostFromLightLevels(final BlockPos pos) {
        return this.delegate.getPathfindingCostFromLightLevels(pos);
    }
    
    @Override
    public float getLightLevelDependentMagicValue(final BlockPos pos) {
        return this.delegate.getLightLevelDependentMagicValue(pos);
    }
    
    @Override
    public ChunkAccess getChunk(final BlockPos pos) {
        return this.delegate.getChunk(pos);
    }
    
    @Override
    public ChunkAccess getChunk(final int chunkX, final int chunkZ) {
        return this.delegate.getChunk(chunkX, chunkZ);
    }
    
    @Override
    public ChunkAccess getChunk(final int chunkX, final int chunkZ, final ChunkStatus chunkStatus) {
        return this.delegate.getChunk(chunkX, chunkZ, chunkStatus);
    }
    
    @Override
    public BlockGetter getChunkForCollisions(final int chunkX, final int chunkZ) {
        return this.delegate.getChunkForCollisions(chunkX, chunkZ);
    }
    
    @Override
    public boolean isWaterAt(final BlockPos pos) {
        return this.delegate.isWaterAt(pos);
    }
    
    @Override
    public boolean containsAnyLiquid(final AABB box) {
        return this.delegate.containsAnyLiquid(box);
    }
    
    @Override
    public int getMaxLocalRawBrightness(final BlockPos pos) {
        return this.delegate.getMaxLocalRawBrightness(pos);
    }
    
    @Override
    public int getMaxLocalRawBrightness(final BlockPos pos, final int ambientDarkness) {
        return this.delegate.getMaxLocalRawBrightness(pos, ambientDarkness);
    }
    
    @Override
    public boolean hasChunkAt(final int x, final int z) {
        return this.delegate.hasChunkAt(x, z);
    }
    
    @Override
    public boolean hasChunkAt(final BlockPos pos) {
        return this.delegate.hasChunkAt(pos);
    }
    
    @Override
    public boolean hasChunksAt(final BlockPos from, final BlockPos to) {
        return this.delegate.hasChunksAt(from, to);
    }
    
    @Override
    public boolean hasChunksAt(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        return this.delegate.hasChunksAt(minX, minY, minZ, maxX, maxY, maxZ);
    }
    
    @Override
    public boolean hasChunksAt(final int minX, final int minZ, final int maxX, final int maxZ) {
        return this.delegate.hasChunksAt(minX, minZ, maxX, maxZ);
    }
    
    @Override
    public RegistryAccess registryAccess() {
        return this.delegate.registryAccess();
    }
    
    @Override
    public FeatureFlagSet enabledFeatures() {
        return this.delegate.enabledFeatures();
    }
    
    @Override
    public EnvironmentAttributeReader environmentAttributes() {
        return this.delegate.environmentAttributes();
    }
    
    @Override
    public <T> HolderLookup<T> holderLookup(final ResourceKey<? extends Registry<? extends T>> registryKey) {
        return this.delegate.holderLookup(registryKey);
    }
    
    @Override
    public float getShade(final Direction direction, final boolean shade) {
        return this.delegate.getShade(direction, shade);
    }
    
    @Override
    public LevelLightEngine getLightEngine() {
        return this.delegate.getLightEngine();
    }
    
    @Override
    public int getBrightness(final LightLayer type, final BlockPos pos) {
        return this.delegate.getBrightness(type, pos);
    }
    
    @Override
    public int getRawBrightness(final BlockPos pos, final int ambientDarkness) {
        return this.delegate.getRawBrightness(pos, ambientDarkness);
    }
    
    @Override
    public boolean canSeeSky(final BlockPos pos) {
        return this.delegate.canSeeSky(pos);
    }
    
    @Override
    public WorldBorder getWorldBorder() {
        return this.delegate.getWorldBorder();
    }
    
    @Override
    public boolean isUnobstructed(final BlockState state, final BlockPos pos, final CollisionContext context) {
        return this.delegate.isUnobstructed(state, pos, context);
    }
    
    @Override
    public boolean isUnobstructed(final Entity entity) {
        return this.delegate.isUnobstructed(entity);
    }
    
    @Override
    public boolean noCollision(final AABB collisionBox) {
        return this.delegate.noCollision(collisionBox);
    }
    
    @Override
    public boolean noCollision(final Entity entity) {
        return this.delegate.noCollision(entity);
    }
    
    @Override
    public boolean noCollision(final Entity entity, final AABB collisionBox) {
        return this.delegate.noCollision(entity, collisionBox);
    }
    
    @Override
    public boolean noCollision(final Entity entity, final AABB collisionBox, final boolean checkFluid) {
        return this.delegate.noCollision(entity, collisionBox, checkFluid);
    }
    
    @Override
    public boolean noBlockCollision(final Entity entity, final AABB collisionBox) {
        return this.delegate.noBlockCollision(entity, collisionBox);
    }
    
    @Override
    public Iterable<VoxelShape> getCollisions(final Entity entity, final AABB collisionBox) {
        return this.delegate.getCollisions(entity, collisionBox);
    }
    
    @Override
    public Iterable<VoxelShape> getBlockCollisions(final Entity entity, final AABB collisionBox) {
        return this.delegate.getBlockCollisions(entity, collisionBox);
    }
    
    @Override
    public Iterable<VoxelShape> getBlockAndLiquidCollisions(final Entity entity, final AABB collisionBox) {
        return this.delegate.getBlockAndLiquidCollisions(entity, collisionBox);
    }
    
    @Override
    public BlockHitResult clipIncludingBorder(final ClipContext clipContext) {
        return this.delegate.clipIncludingBorder(clipContext);
    }
    
    @Override
    public boolean collidesWithSuffocatingBlock(final Entity entity, final AABB box) {
        return this.delegate.collidesWithSuffocatingBlock(entity, box);
    }
    
    @Override
    public Optional<BlockPos> findSupportingBlock(final Entity entity, final AABB box) {
        return this.delegate.findSupportingBlock(entity, box);
    }
    
    @Override
    public Optional<Vec3> findFreePosition(final Entity entity, final VoxelShape shape, final Vec3 pos, final double x, final double y, final double z) {
        return this.delegate.findFreePosition(entity, shape, pos, x, y, z);
    }
    
    @Override
    public int getDirectSignal(final BlockPos pos, final Direction direction) {
        return this.delegate.getDirectSignal(pos, direction);
    }
    
    @Override
    public int getDirectSignalTo(final BlockPos pos) {
        return this.delegate.getDirectSignalTo(pos);
    }
    
    @Override
    public int getControlInputSignal(final BlockPos pos, final Direction direction, final boolean diodesOnly) {
        return this.delegate.getControlInputSignal(pos, direction, diodesOnly);
    }
    
    @Override
    public boolean hasSignal(final BlockPos pos, final Direction direction) {
        return this.delegate.hasSignal(pos, direction);
    }
    
    @Override
    public int getSignal(final BlockPos pos, final Direction direction) {
        return this.delegate.getSignal(pos, direction);
    }
    
    @Override
    public boolean hasNeighborSignal(final BlockPos pos) {
        return this.delegate.hasNeighborSignal(pos);
    }
    
    @Override
    public int getBestNeighborSignal(final BlockPos pos) {
        return this.delegate.getBestNeighborSignal(pos);
    }
    
    @Override
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return this.delegate.getBlockEntity(pos);
    }
    
    @Override
    public BlockState getBlockState(final BlockPos pos) {
        return this.delegate.getBlockState(pos);
    }
    
    @Override
    public FluidState getFluidState(final BlockPos pos) {
        return this.delegate.getFluidState(pos);
    }
    
    @Override
    public int getLightEmission(final BlockPos pos) {
        return this.delegate.getLightEmission(pos);
    }
    
    @Override
    public Stream<BlockState> getBlockStates(final AABB area) {
        return this.delegate.getBlockStates(area);
    }
    
    @Override
    public BlockHitResult isBlockInLine(final ClipBlockStateContext context) {
        return this.delegate.isBlockInLine(context);
    }
    
    @Override
    public BlockHitResult clip(final ClipContext traverseContext, final BlockPos traversePos) {
        return this.delegate.clip(traverseContext, traversePos);
    }
    
    @Override
    public BlockHitResult clip(final ClipContext context) {
        return this.delegate.clip(context);
    }
    
    @Override
    public BlockHitResult clipWithInteractionOverride(final Vec3 startVec, final Vec3 endVec, final BlockPos pos, final VoxelShape shape, final BlockState state) {
        return this.delegate.clipWithInteractionOverride(startVec, endVec, pos, shape, state);
    }
    
    @Override
    public double getBlockFloorHeight(final VoxelShape shape, final Supplier<VoxelShape> belowShapeSupplier) {
        return this.delegate.getBlockFloorHeight(shape, belowShapeSupplier);
    }
    
    @Override
    public double getBlockFloorHeight(final BlockPos pos) {
        return this.delegate.getBlockFloorHeight(pos);
    }
    
    @Override
    public List<Entity> getEntities(final Entity except, final AABB area, final Predicate<? super Entity> predicate) {
        return this.delegate.getEntities(except, area, predicate);
    }
    
    @Override
    public <T extends Entity> List<T> getEntities(final EntityTypeTest<Entity, T> entityTypeTest, final AABB bounds, final Predicate<? super T> predicate) {
        return this.delegate.getEntities(entityTypeTest, bounds, predicate);
    }
    
    @Override
    public <T extends Entity> List<T> getEntitiesOfClass(final Class<T> entityClass, final AABB area, final Predicate<? super T> filter) {
        return this.delegate.getEntitiesOfClass(entityClass, area, filter);
    }
    
    @Override
    public List<? extends Player> players() {
        return this.delegate.players();
    }
    
    @Override
    public List<Entity> getEntities(final Entity except, final AABB area) {
        return this.delegate.getEntities(except, area);
    }
    
    @Override
    public <T extends Entity> List<T> getEntitiesOfClass(final Class<T> entityClass, final AABB area) {
        return this.delegate.getEntitiesOfClass(entityClass, area);
    }
    
    @Override
    public Player getNearestPlayer(final double x, final double y, final double z, final double maxDistance, final Predicate<Entity> targetPredicate) {
        return this.delegate.getNearestPlayer(x, y, z, maxDistance, targetPredicate);
    }
    
    @Override
    public Player getNearestPlayer(final Entity entity, final double maxDistance) {
        return this.delegate.getNearestPlayer(entity, maxDistance);
    }
    
    @Override
    public Player getNearestPlayer(final double x, final double y, final double z, final double maxDistance, final boolean ignoreCreative) {
        return this.delegate.getNearestPlayer(x, y, z, maxDistance, ignoreCreative);
    }
    
    @Override
    public boolean hasNearbyAlivePlayer(final double x, final double y, final double z, final double distance) {
        return this.delegate.hasNearbyAlivePlayer(x, y, z, distance);
    }
    
    @Override
    public Player getPlayerByUUID(final UUID uuid) {
        return this.delegate.getPlayerByUUID(uuid);
    }
    
    @Override
    public boolean setBlock(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags, final int recursionLeft) {
        return this.delegate.setBlock(pos, state, flags, recursionLeft);
    }
    
    @Override
    public boolean setBlock(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags) {
        return this.delegate.setBlock(pos, state, flags);
    }
    
    @Override
    public boolean removeBlock(final BlockPos pos, final boolean isMoving) {
        return this.delegate.removeBlock(pos, isMoving);
    }
    
    @Override
    public boolean destroyBlock(final BlockPos pos, final boolean dropBlock) {
        return this.delegate.destroyBlock(pos, dropBlock);
    }
    
    @Override
    public boolean destroyBlock(final BlockPos pos, final boolean dropBlock, final Entity entity) {
        return this.delegate.destroyBlock(pos, dropBlock, entity);
    }
    
    @Override
    public boolean destroyBlock(final BlockPos pos, final boolean dropBlock, final Entity entity, final int recursionLeft) {
        return this.delegate.destroyBlock(pos, dropBlock, entity, recursionLeft);
    }
    
    @Override
    public boolean addFreshEntity(final Entity entity) {
        return this.delegate.addFreshEntity(entity);
    }
    
    @Override
    public boolean addFreshEntity(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        return this.delegate.addFreshEntity(entity, reason);
    }
    
    @Override
    public int getMaxY() {
        return this.delegate.getMaxY();
    }
    
    @Override
    public int getSectionsCount() {
        return this.delegate.getSectionsCount();
    }
    
    @Override
    public int getMinSectionY() {
        return this.delegate.getMinSectionY();
    }
    
    @Override
    public int getMaxSectionY() {
        return this.delegate.getMaxSectionY();
    }
    
    @Override
    public boolean isInsideBuildHeight(final int y) {
        return this.delegate.isInsideBuildHeight(y);
    }
    
    @Override
    public boolean isOutsideBuildHeight(final BlockPos pos) {
        return this.delegate.isOutsideBuildHeight(pos);
    }
    
    @Override
    public boolean isOutsideBuildHeight(final int y) {
        return this.delegate.isOutsideBuildHeight(y);
    }
    
    @Override
    public int getSectionIndex(final int y) {
        return this.delegate.getSectionIndex(y);
    }
    
    @Override
    public int getSectionIndexFromSectionY(final int sectionIndex) {
        return this.delegate.getSectionIndexFromSectionY(sectionIndex);
    }
    
    @Override
    public int getSectionYFromSectionIndex(final int sectionIndex) {
        return this.delegate.getSectionYFromSectionIndex(sectionIndex);
    }
    
    @Override
    public boolean isStateAtPosition(final BlockPos pos, final Predicate<BlockState> state) {
        return this.delegate.isStateAtPosition(pos, state);
    }
    
    @Override
    public boolean isFluidAtPosition(final BlockPos pos, final Predicate<FluidState> predicate) {
        return this.delegate.isFluidAtPosition(pos, predicate);
    }
    
    @Nullable
    @Override
    public BlockState getBlockStateIfLoaded(final BlockPos pos) {
        return this.delegate.getBlockStateIfLoaded(pos);
    }
    
    @Nullable
    @Override
    public FluidState getFluidIfLoaded(final BlockPos pos) {
        return this.delegate.getFluidIfLoaded(pos);
    }
    
    @Nullable
    @Override
    public ChunkAccess getChunkIfLoadedImmediately(final int x, final int z) {
        return this.delegate.getChunkIfLoadedImmediately(x, z);
    }
}
