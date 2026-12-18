// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import net.minecraft.world.ticks.TickPriority;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.core.Direction;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityTypeTest;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.WorldGenLevel;

public class DummyGeneratorAccess implements WorldGenLevel
{
    public static final WorldGenLevel INSTANCE;
    
    protected DummyGeneratorAccess() {
    }
    
    @Override
    public long getSeed() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public ServerLevel getLevel() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public long nextSubTickCount() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public LevelTickAccess<Block> getBlockTicks() {
        return BlackholeTickAccess.emptyLevelList();
    }
    
    @Override
    public void scheduleTick(final BlockPos pos, final Block block, final int delay) {
    }
    
    @Override
    public LevelTickAccess<Fluid> getFluidTicks() {
        return BlackholeTickAccess.emptyLevelList();
    }
    
    @Override
    public LevelData getLevelData() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public DifficultyInstance getCurrentDifficultyAt(final BlockPos pos) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public MinecraftServer getServer() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public ChunkSource getChunkSource() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public RandomSource getRandom() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public void playSound(final Entity source, final BlockPos pos, final SoundEvent sound, final SoundSource category, final float volume, final float pitch) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public void addParticle(final ParticleOptions parameters, final double x, final double y, final double z, final double velocityX, final double velocityY, final double velocityZ) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public void levelEvent(final Entity entity, final int eventId, final BlockPos pos, final int data) {
    }
    
    @Override
    public void gameEvent(final Holder<GameEvent> event, final Vec3 emitterPos, final GameEvent.Context emitter) {
    }
    
    @Override
    public List<Entity> getEntities(final Entity except, final AABB box, final Predicate<? super Entity> predicate) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public <T extends Entity> List<T> getEntities(final EntityTypeTest<Entity, T> filter, final AABB box, final Predicate<? super T> predicate) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public List<? extends Player> players() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public ChunkAccess getChunk(final int chunkX, final int chunkZ, final ChunkStatus leastStatus, final boolean create) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public int getHeight(final Heightmap.Types heightmap, final int x, final int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public int getSkyDarken() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public BiomeManager getBiomeManager() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public Holder<Biome> getUncachedNoiseBiome(final int biomeX, final int biomeY, final int biomeZ) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public boolean isClientSide() {
        return false;
    }
    
    @Override
    public int getSeaLevel() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public DimensionType dimensionType() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public RegistryAccess registryAccess() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public FeatureFlagSet enabledFeatures() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public EnvironmentAttributeReader environmentAttributes() {
        return EnvironmentAttributeReader.EMPTY;
    }
    
    @Override
    public float getShade(final Direction direction, final boolean shaded) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public LevelLightEngine getLightEngine() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public BlockEntity getBlockEntity(final BlockPos pos) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public BlockState getBlockState(final BlockPos pos) {
        return Blocks.AIR.defaultBlockState();
    }
    
    @Override
    public FluidState getFluidState(final BlockPos pos) {
        return Fluids.EMPTY.defaultFluidState();
    }
    
    @Override
    public ChunkAccess getChunkIfLoadedImmediately(final int x, final int z) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public BlockState getBlockStateIfLoaded(final BlockPos pos) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public FluidState getFluidIfLoaded(final BlockPos pos) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public WorldBorder getWorldBorder() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public boolean isStateAtPosition(final BlockPos pos, final Predicate<BlockState> state) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public boolean isFluidAtPosition(final BlockPos pos, final Predicate<FluidState> state) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public boolean setBlock(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags, final int recursionLeft) {
        return false;
    }
    
    @Override
    public boolean removeBlock(final BlockPos pos, final boolean move) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public boolean destroyBlock(final BlockPos pos, final boolean drop, final Entity breakingEntity, final int recursionLeft) {
        return false;
    }
    
    @Override
    public void scheduleTick(final BlockPos pos, final Fluid fluid, final int delay) {
    }
    
    @Override
    public void scheduleTick(final BlockPos pos, final Block block, final int delay, final TickPriority priority) {
    }
    
    @Override
    public void scheduleTick(final BlockPos pos, final Fluid fluid, final int delay, final TickPriority priority) {
    }
    
    static {
        INSTANCE = new DummyGeneratorAccess();
    }
}
