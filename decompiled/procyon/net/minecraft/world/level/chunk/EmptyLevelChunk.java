// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine;
import ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk;

public class EmptyLevelChunk extends LevelChunk implements StarlightChunk
{
    private final Holder<Biome> biome;
    
    public EmptyLevelChunk(final Level level, final ChunkPos pos, final Holder<Biome> biome) {
        super(level, pos);
        this.biome = biome;
    }
    
    @Override
    public SWMRNibbleArray[] starlight$getBlockNibbles() {
        return StarLightEngine.getFilledEmptyLight(this.getLevel());
    }
    
    @Override
    public void starlight$setBlockNibbles(final SWMRNibbleArray[] nibbles) {
    }
    
    @Override
    public SWMRNibbleArray[] starlight$getSkyNibbles() {
        return StarLightEngine.getFilledEmptyLight(this.getLevel());
    }
    
    @Override
    public void starlight$setSkyNibbles(final SWMRNibbleArray[] nibbles) {
    }
    
    @Override
    public boolean[] starlight$getSkyEmptinessMap() {
        return null;
    }
    
    @Override
    public void starlight$setSkyEmptinessMap(final boolean[] emptinessMap) {
    }
    
    @Override
    public boolean[] starlight$getBlockEmptinessMap() {
        return null;
    }
    
    @Override
    public void starlight$setBlockEmptinessMap(final boolean[] emptinessMap) {
    }
    
    @Override
    public BlockState getBlockState(final BlockPos pos) {
        return Blocks.VOID_AIR.defaultBlockState();
    }
    
    @Override
    public BlockState getBlockState(final int x, final int y, final int z) {
        return Blocks.VOID_AIR.defaultBlockState();
    }
    
    @Override
    public final FluidState getFluidState(final int x, final int y, final int z) {
        return Fluids.EMPTY.defaultFluidState();
    }
    
    @Override
    public BlockState setBlockState(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags) {
        return null;
    }
    
    @Override
    public FluidState getFluidState(final BlockPos pos) {
        return Fluids.EMPTY.defaultFluidState();
    }
    
    @Override
    public int getLightEmission(final BlockPos pos) {
        return 0;
    }
    
    @Override
    public BlockEntity getBlockEntity(final BlockPos pos, final EntityCreationType creationType) {
        return null;
    }
    
    @Override
    public void addAndRegisterBlockEntity(final BlockEntity blockEntity) {
    }
    
    @Override
    public void setBlockEntity(final BlockEntity blockEntity) {
    }
    
    @Override
    public void removeBlockEntity(final BlockPos pos) {
    }
    
    @Override
    public boolean isEmpty() {
        return true;
    }
    
    @Override
    public boolean isYSpaceEmpty(final int startY, final int endY) {
        return true;
    }
    
    @Override
    public FullChunkStatus getFullStatus() {
        return FullChunkStatus.FULL;
    }
    
    @Override
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z) {
        return this.biome;
    }
}
