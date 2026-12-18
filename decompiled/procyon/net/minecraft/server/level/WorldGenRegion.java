// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.StringConcatFactory;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import com.mojang.logging.LogUtils;
import net.minecraft.world.ticks.TickContainerAccess;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.border.WorldBorder;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.LevelHeightAccessor;
import io.papermc.paper.util.TraceUtil;
import net.minecraft.util.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.core.Direction;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import java.util.function.Predicate;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkDependencies;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.CrashReportDetail;
import java.util.Objects;
import java.util.Locale;
import net.minecraft.CrashReport;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.resources.Identifier;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.WorldGenTickAccess;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.util.StaticCache2D;
import org.slf4j.Logger;
import net.minecraft.world.level.WorldGenLevel;

public class WorldGenRegion implements WorldGenLevel
{
    private static final Logger LOGGER;
    private final StaticCache2D<GenerationChunkHolder> cache;
    private final ChunkAccess center;
    private final ServerLevel level;
    private final long seed;
    private final LevelData levelData;
    private final RandomSource random;
    private final DimensionType dimensionType;
    private final WorldGenTickAccess<Block> blockTicks;
    private final WorldGenTickAccess<Fluid> fluidTicks;
    private final BiomeManager biomeManager;
    private final ChunkStep generatingStep;
    private Supplier<String> currentlyGenerating;
    private final AtomicLong subTickCount;
    private static final Identifier WORLDGEN_REGION_RANDOM;
    private boolean hasSetFarWarned;
    
    @Override
    public int getBrightness(final LightLayer lightLayer, final BlockPos blockPos) {
        final ChunkAccess chunk = this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
        if (!chunk.isLightCorrect()) {
            return 0;
        }
        return this.getLightEngine().getLayerListener(lightLayer).getLightValue(blockPos);
    }
    
    @Override
    public int getRawBrightness(final BlockPos blockPos, final int subtract) {
        final ChunkAccess chunk = this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
        if (!chunk.isLightCorrect()) {
            return 0;
        }
        return this.getLightEngine().getRawBrightness(blockPos, subtract);
    }
    
    public WorldGenRegion(final ServerLevel level, final StaticCache2D<GenerationChunkHolder> cache, final ChunkStep generatingStep, final ChunkAccess center) {
        this.blockTicks = new WorldGenTickAccess<Block>(blockPos -> this.getChunk(blockPos).getBlockTicks());
        this.fluidTicks = new WorldGenTickAccess<Fluid>(blockPos -> this.getChunk(blockPos).getFluidTicks());
        this.subTickCount = new AtomicLong();
        this.hasSetFarWarned = false;
        this.generatingStep = generatingStep;
        this.cache = cache;
        this.center = center;
        this.level = level;
        this.seed = level.getSeed();
        this.levelData = level.getLevelData();
        this.random = level.getChunkSource().randomState().getOrCreateRandomFactory(WorldGenRegion.WORLDGEN_REGION_RANDOM).at(this.center.getPos().getWorldPosition());
        this.dimensionType = level.dimensionType();
        this.biomeManager = new BiomeManager(this, BiomeManager.obfuscateSeed(this.seed));
    }
    
    public boolean isOldChunkAround(final ChunkPos pos, final int radius) {
        return this.level.getChunkSource().chunkMap.isOldChunkAround(pos, radius);
    }
    
    public ChunkPos getCenter() {
        return this.center.getPos();
    }
    
    @Override
    public void setCurrentlyGenerating(final Supplier<String> currentlyGenerating) {
        this.currentlyGenerating = currentlyGenerating;
    }
    
    @Override
    public ChunkAccess getChunk(final int chunkX, final int chunkZ) {
        return this.getChunk(chunkX, chunkZ, ChunkStatus.EMPTY);
    }
    
    @Override
    public ChunkAccess getChunk(final int x, final int z, final ChunkStatus chunkStatus, final boolean requireChunk) {
        final int chessboardDistance = this.center.getPos().getChessboardDistance(x, z);
        final ChunkStatus chunkStatus2 = (chessboardDistance >= this.generatingStep.directDependencies().size()) ? null : this.generatingStep.directDependencies().get(chessboardDistance);
        GenerationChunkHolder generationChunkHolder;
        if (chunkStatus2 != null) {
            generationChunkHolder = this.cache.get(x, z);
            if (chunkStatus.isOrBefore(chunkStatus2)) {
                final ChunkAccess chunkIfPresentUnchecked = generationChunkHolder.getChunkIfPresentUnchecked(chunkStatus2);
                if (chunkIfPresentUnchecked != null) {
                    return chunkIfPresentUnchecked;
                }
            }
        }
        else {
            generationChunkHolder = null;
        }
        final CrashReport crashReport = CrashReport.forThrowable(new IllegalStateException("Requested chunk unavailable during world generation"), "Exception generating new chunk");
        final CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk request details");
        crashReportCategory.setDetail("Requested chunk", String.format(Locale.ROOT, "%d, %d", x, z));
        crashReportCategory.setDetail("Generating status", () -> this.generatingStep.targetStatus().getName());
        final CrashReportCategory crashReportCategory2 = crashReportCategory;
        final String name = "Requested status";
        Objects.requireNonNull(chunkStatus);
        crashReportCategory2.setDetail(name, chunkStatus::getName);
        crashReportCategory.setDetail("Actual status", () -> (generationChunkHolder == null) ? "[out of cache bounds]" : generationChunkHolder.getPersistedStatus().getName());
        crashReportCategory.setDetail("Maximum allowed status", () -> (chunkStatus1 == null) ? "null" : chunkStatus1.getName());
        final CrashReportCategory crashReportCategory3 = crashReportCategory;
        final String name2 = "Dependencies";
        final ChunkDependencies directDependencies = this.generatingStep.directDependencies();
        Objects.requireNonNull(directDependencies);
        crashReportCategory3.setDetail(name2, (CrashReportDetail<String>)directDependencies::toString);
        crashReportCategory.setDetail("Requested distance", chessboardDistance);
        final CrashReportCategory crashReportCategory4 = crashReportCategory;
        final String name3 = "Generating chunk";
        final ChunkPos pos = this.center.getPos();
        Objects.requireNonNull(pos);
        crashReportCategory4.setDetail(name3, (CrashReportDetail<String>)pos::toString);
        throw new ReportedException(crashReport);
    }
    
    @Override
    public boolean hasChunk(final int chunkX, final int chunkZ) {
        final int chessboardDistance = this.center.getPos().getChessboardDistance(chunkX, chunkZ);
        return chessboardDistance < this.generatingStep.directDependencies().size();
    }
    
    @Override
    public ChunkAccess getChunkIfLoadedImmediately(final int x, final int z) {
        return this.getChunk(x, z, ChunkStatus.FULL, false);
    }
    
    @Override
    public final BlockState getBlockStateIfLoaded(final BlockPos pos) {
        final ChunkAccess chunk = this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
        return (chunk == null) ? null : chunk.getBlockState(pos);
    }
    
    @Override
    public final FluidState getFluidIfLoaded(final BlockPos pos) {
        final ChunkAccess chunk = this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
        return (chunk == null) ? null : chunk.getFluidState(pos);
    }
    
    @Override
    public BlockState getBlockState(final BlockPos pos) {
        return this.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ())).getBlockState(pos);
    }
    
    @Override
    public FluidState getFluidState(final BlockPos pos) {
        return this.getChunk(pos).getFluidState(pos);
    }
    
    @Override
    public Player getNearestPlayer(final double x, final double y, final double z, final double distance, final Predicate<Entity> predicate) {
        return null;
    }
    
    @Override
    public int getSkyDarken() {
        return 0;
    }
    
    @Override
    public BiomeManager getBiomeManager() {
        return this.biomeManager;
    }
    
    @Override
    public Holder<Biome> getUncachedNoiseBiome(final int x, final int y, final int z) {
        return this.level.getUncachedNoiseBiome(x, y, z);
    }
    
    @Override
    public float getShade(final Direction direction, final boolean shade) {
        return 1.0f;
    }
    
    @Override
    public LevelLightEngine getLightEngine() {
        return this.level.getLightEngine();
    }
    
    @Override
    public boolean destroyBlock(final BlockPos pos, final boolean dropBlock, final Entity entity, final int recursionLeft) {
        final BlockState blockState = this.getBlockState(pos);
        if (blockState.isAir()) {
            return false;
        }
        if (dropBlock) {
            WorldGenRegion.LOGGER.warn("Potential async entity add during worldgen", new Throwable());
        }
        return this.setBlock(pos, Blocks.AIR.defaultBlockState(), 3, recursionLeft);
    }
    
    @Override
    public BlockEntity getBlockEntity(final BlockPos pos) {
        final ChunkAccess chunk = this.getChunk(pos);
        BlockEntity blockEntity = chunk.getBlockEntity(pos);
        if (blockEntity != null) {
            return blockEntity;
        }
        final CompoundTag blockEntityNbt = chunk.getBlockEntityNbt(pos);
        final BlockState blockState = chunk.getBlockState(pos);
        if (blockEntityNbt != null) {
            if ("DUMMY".equals(blockEntityNbt.getStringOr("id", ""))) {
                if (!blockState.hasBlockEntity()) {
                    return null;
                }
                blockEntity = ((EntityBlock)blockState.getBlock()).newBlockEntity(pos, blockState);
            }
            else {
                blockEntity = BlockEntity.loadStatic(pos, blockState, blockEntityNbt, this.level.registryAccess());
            }
            if (blockEntity != null) {
                chunk.setBlockEntity(blockEntity);
                return blockEntity;
            }
        }
        if (blockState.hasBlockEntity()) {
            WorldGenRegion.LOGGER.warn("Tried to access a block entity before it was created. {}", pos);
        }
        return null;
    }
    
    @Override
    public boolean ensureCanWrite(final BlockPos pos) {
        final int sectionPosX = SectionPos.blockToSectionCoord(pos.getX());
        final int sectionPosZ = SectionPos.blockToSectionCoord(pos.getZ());
        final ChunkPos center = this.getCenter();
        final int abs = Math.abs(center.x - sectionPosX);
        final int abs2 = Math.abs(center.z - sectionPosZ);
        if (abs <= this.generatingStep.blockStateWriteRadius() && abs2 <= this.generatingStep.blockStateWriteRadius()) {
            if (this.center.isUpgrading()) {
                final LevelHeightAccessor heightAccessorForGeneration = this.center.getHeightAccessorForGeneration();
                if (heightAccessorForGeneration.isOutsideBuildHeight(pos.getY())) {
                    return false;
                }
            }
            return true;
        }
        if (!this.hasSetFarWarned) {
            Util.logAndPauseIfInIde("Detected setBlock in a far chunk [" + sectionPosX + ", " + sectionPosZ + "], pos: " + String.valueOf(pos) + ", status: " + String.valueOf(this.generatingStep.targetStatus()) + ((this.currentlyGenerating == null) ? "" : /* invokedynamic(!) */ProcyonInvokeDynamicHelper_9.invoke((String)this.currentlyGenerating.get())));
            this.hasSetFarWarned = true;
            if (this.getServer() != null && this.getServer().isDebugging()) {
                TraceUtil.dumpTraceForThread("far setBlock call");
            }
        }
        return false;
    }
    
    @Override
    public boolean setBlock(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags, final int recursionLeft) {
        if (!this.ensureCanWrite(pos)) {
            return false;
        }
        final ChunkAccess chunk = this.getChunk(pos);
        final BlockState blockState = chunk.setBlockState(pos, state, flags);
        final BlockState previousBlockState;
        if ((previousBlockState = blockState) != null) {
            this.level.updatePOIOnBlockStateChange(pos, blockState, state);
        }
        if (state.hasBlockEntity()) {
            if (chunk.getPersistedStatus().getChunkType() == ChunkType.LEVELCHUNK) {
                final BlockEntity blockEntity = ((EntityBlock)state.getBlock()).newBlockEntity(pos, state);
                if (blockEntity != null) {
                    chunk.setBlockEntity(blockEntity);
                }
                else {
                    chunk.removeBlockEntity(pos);
                }
            }
            else {
                if (previousBlockState != null && !Objects.equals(previousBlockState.getBlock(), state.getBlock())) {
                    chunk.removeBlockEntity(pos);
                }
                final CompoundTag compoundTag = new CompoundTag();
                compoundTag.putInt("x", pos.getX());
                compoundTag.putInt("y", pos.getY());
                compoundTag.putInt("z", pos.getZ());
                compoundTag.putString("id", "DUMMY");
                chunk.setBlockEntityNbt(compoundTag);
            }
        }
        else if (blockState != null && blockState.hasBlockEntity()) {
            chunk.removeBlockEntity(pos);
        }
        if (state.hasPostProcess(this, pos) && (flags & 0x10) == 0x0) {
            this.markPosForPostprocessing(pos);
        }
        return true;
    }
    
    private void markPosForPostprocessing(final BlockPos pos) {
        this.getChunk(pos).markPosForPostprocessing(pos);
    }
    
    @Override
    public boolean addFreshEntity(final Entity entity) {
        return this.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }
    
    @Override
    public boolean addFreshEntity(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        final int sectionPosX = SectionPos.blockToSectionCoord(entity.getBlockX());
        final int sectionPosZ = SectionPos.blockToSectionCoord(entity.getBlockZ());
        this.getChunk(sectionPosX, sectionPosZ).addEntity(entity);
        return true;
    }
    
    @Override
    public boolean removeBlock(final BlockPos pos, final boolean movedByPiston) {
        return this.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }
    
    @Override
    public WorldBorder getWorldBorder() {
        return this.level.getWorldBorder();
    }
    
    @Override
    public boolean isClientSide() {
        return false;
    }
    
    @Deprecated
    @Override
    public ServerLevel getLevel() {
        return this.level;
    }
    
    @Override
    public RegistryAccess registryAccess() {
        return this.level.registryAccess();
    }
    
    @Override
    public FeatureFlagSet enabledFeatures() {
        return this.level.enabledFeatures();
    }
    
    @Override
    public LevelData getLevelData() {
        return this.levelData;
    }
    
    @Override
    public DifficultyInstance getCurrentDifficultyAt(final BlockPos pos) {
        if (!this.hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()))) {
            throw new RuntimeException("We are asking a region for a chunk out of bound");
        }
        return new DifficultyInstance(this.level.getDifficulty(), this.level.getDayTime(), 0L, this.level.getMoonBrightness(pos));
    }
    
    @Override
    public MinecraftServer getServer() {
        return this.level.getServer();
    }
    
    @Override
    public ChunkSource getChunkSource() {
        return this.level.getChunkSource();
    }
    
    @Override
    public long getSeed() {
        return this.seed;
    }
    
    @Override
    public LevelTickAccess<Block> getBlockTicks() {
        return this.blockTicks;
    }
    
    @Override
    public LevelTickAccess<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }
    
    @Override
    public int getSeaLevel() {
        return this.level.getSeaLevel();
    }
    
    @Override
    public RandomSource getRandom() {
        return this.random;
    }
    
    @Override
    public int getHeight(final Heightmap.Types heightmapType, final int x, final int z) {
        return this.getChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z)).getHeight(heightmapType, x & 0xF, z & 0xF) + 1;
    }
    
    @Override
    public void playSound(final Entity entity, final BlockPos pos, final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
    }
    
    @Override
    public void addParticle(final ParticleOptions options, final double x, final double y, final double z, final double xSpeed, final double ySpeed, final double zSpeed) {
    }
    
    @Override
    public void levelEvent(final Entity entity, final int type, final BlockPos pos, final int data) {
    }
    
    @Override
    public void gameEvent(final Holder<GameEvent> gameEvent, final Vec3 pos, final GameEvent.Context context) {
    }
    
    @Override
    public DimensionType dimensionType() {
        return this.dimensionType;
    }
    
    @Override
    public boolean isStateAtPosition(final BlockPos pos, final Predicate<BlockState> state) {
        return state.test(this.getBlockState(pos));
    }
    
    @Override
    public boolean isFluidAtPosition(final BlockPos pos, final Predicate<FluidState> predicate) {
        return predicate.test(this.getFluidState(pos));
    }
    
    @Override
    public <T extends Entity> List<T> getEntities(final EntityTypeTest<Entity, T> entityTypeTest, final AABB bounds, final Predicate<? super T> predicate) {
        return Collections.emptyList();
    }
    
    @Override
    public List<Entity> getEntities(final Entity entity, final AABB boundingBox, final Predicate<? super Entity> predicate) {
        return Collections.emptyList();
    }
    
    @Override
    public List<Player> players() {
        return Collections.emptyList();
    }
    
    @Override
    public int getMinY() {
        return this.level.getMinY();
    }
    
    @Override
    public int getHeight() {
        return this.level.getHeight();
    }
    
    @Override
    public long nextSubTickCount() {
        return this.subTickCount.getAndIncrement();
    }
    
    @Override
    public EnvironmentAttributeReader environmentAttributes() {
        return EnvironmentAttributeReader.EMPTY;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        WORLDGEN_REGION_RANDOM = Identifier.withDefaultNamespace("worldgen_region_random");
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_9
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_9.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_9.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_9.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_9.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_9.LOOKUP;
                try {
                    handle = ((CallSite)StringConcatFactory.makeConcatWithConstants(lookup, "makeConcatWithConstants", MethodType.methodType(String.class, String.class), ", currently generating: \u0001")).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_9.fence = 1;
                ProcyonInvokeDynamicHelper_9.handle = handle;
                ProcyonInvokeDynamicHelper_9.fence = 0;
            }
            return handle;
        }
        
        private static String invoke(String p0) {
            try {
                return ProcyonInvokeDynamicHelper_9.handle().invokeExact(p0);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
