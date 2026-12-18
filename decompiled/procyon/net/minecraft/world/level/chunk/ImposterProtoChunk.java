// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.util.Util;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.TickContainerAccess;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray;
import ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk;

public class ImposterProtoChunk extends ProtoChunk implements StarlightChunk
{
    private final LevelChunk wrapped;
    private final boolean allowWrites;
    
    public ImposterProtoChunk(final LevelChunk wrapped, final boolean allowWrites) {
        super(wrapped.getPos(), UpgradeData.EMPTY, wrapped.levelHeightAccessor, wrapped.getLevel().palettedContainerFactory(), wrapped.getBlendingData());
        this.wrapped = wrapped;
        this.allowWrites = allowWrites;
    }
    
    @Override
    public SWMRNibbleArray[] starlight$getBlockNibbles() {
        return this.wrapped.starlight$getBlockNibbles();
    }
    
    @Override
    public void starlight$setBlockNibbles(final SWMRNibbleArray[] nibbles) {
        this.wrapped.starlight$setBlockNibbles(nibbles);
    }
    
    @Override
    public SWMRNibbleArray[] starlight$getSkyNibbles() {
        return this.wrapped.starlight$getSkyNibbles();
    }
    
    @Override
    public void starlight$setSkyNibbles(final SWMRNibbleArray[] nibbles) {
        this.wrapped.starlight$setSkyNibbles(nibbles);
    }
    
    @Override
    public boolean[] starlight$getSkyEmptinessMap() {
        return this.wrapped.starlight$getSkyEmptinessMap();
    }
    
    @Override
    public void starlight$setSkyEmptinessMap(final boolean[] emptinessMap) {
        this.wrapped.starlight$setSkyEmptinessMap(emptinessMap);
    }
    
    @Override
    public boolean[] starlight$getBlockEmptinessMap() {
        return this.wrapped.starlight$getBlockEmptinessMap();
    }
    
    @Override
    public void starlight$setBlockEmptinessMap(final boolean[] emptinessMap) {
        this.wrapped.starlight$setBlockEmptinessMap(emptinessMap);
    }
    
    @Override
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return this.wrapped.getBlockEntity(pos);
    }
    
    @Override
    public BlockState getBlockState(final BlockPos pos) {
        return this.wrapped.getBlockState(pos);
    }
    
    @Override
    public final BlockState getBlockState(final int x, final int y, final int z) {
        return this.wrapped.getBlockStateFinal(x, y, z);
    }
    
    @Override
    public final FluidState getFluidState(final int x, final int y, final int z) {
        return this.wrapped.getFluidState(x, y, z);
    }
    
    @Override
    public FluidState getFluidState(final BlockPos pos) {
        return this.wrapped.getFluidState(pos);
    }
    
    @Override
    public LevelChunkSection getSection(final int index) {
        return this.allowWrites ? this.wrapped.getSection(index) : super.getSection(index);
    }
    
    @Override
    public BlockState setBlockState(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags) {
        return this.allowWrites ? this.wrapped.setBlockState(pos, state, flags) : null;
    }
    
    @Override
    public void setBlockEntity(final BlockEntity blockEntity) {
        if (this.allowWrites) {
            this.wrapped.setBlockEntity(blockEntity);
        }
    }
    
    @Override
    public void addEntity(final Entity entity) {
        if (this.allowWrites) {
            this.wrapped.addEntity(entity);
        }
    }
    
    @Override
    public void setPersistedStatus(final ChunkStatus status) {
        if (this.allowWrites) {
            super.setPersistedStatus(status);
        }
    }
    
    @Override
    public LevelChunkSection[] getSections() {
        return this.wrapped.getSections();
    }
    
    @Override
    public void setHeightmap(final Heightmap.Types type, final long[] data) {
    }
    
    private Heightmap.Types fixType(final Heightmap.Types type) {
        if (type == Heightmap.Types.WORLD_SURFACE_WG) {
            return Heightmap.Types.WORLD_SURFACE;
        }
        return (type == Heightmap.Types.OCEAN_FLOOR_WG) ? Heightmap.Types.OCEAN_FLOOR : type;
    }
    
    @Override
    public Heightmap getOrCreateHeightmapUnprimed(final Heightmap.Types type) {
        return this.wrapped.getOrCreateHeightmapUnprimed(type);
    }
    
    @Override
    public int getHeight(final Heightmap.Types type, final int x, final int z) {
        return this.wrapped.getHeight(this.fixType(type), x, z);
    }
    
    @Override
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z) {
        return this.wrapped.getNoiseBiome(x, y, z);
    }
    
    @Override
    public ChunkPos getPos() {
        return this.wrapped.getPos();
    }
    
    @Override
    public StructureStart getStartForStructure(final Structure structure) {
        return this.wrapped.getStartForStructure(structure);
    }
    
    @Override
    public void setStartForStructure(final Structure structure, final StructureStart structureStart) {
    }
    
    @Override
    public Map<Structure, StructureStart> getAllStarts() {
        return this.wrapped.getAllStarts();
    }
    
    @Override
    public void setAllStarts(final Map<Structure, StructureStart> structureStarts) {
    }
    
    @Override
    public LongSet getReferencesForStructure(final Structure structure) {
        return this.wrapped.getReferencesForStructure(structure);
    }
    
    @Override
    public void addReferenceForStructure(final Structure structure, final long reference) {
    }
    
    @Override
    public Map<Structure, LongSet> getAllReferences() {
        return this.wrapped.getAllReferences();
    }
    
    @Override
    public void setAllReferences(final Map<Structure, LongSet> structureReferencesMap) {
    }
    
    @Override
    public void markUnsaved() {
        this.wrapped.markUnsaved();
    }
    
    @Override
    public boolean canBeSerialized() {
        return false;
    }
    
    @Override
    public boolean tryMarkSaved() {
        return false;
    }
    
    @Override
    public boolean isUnsaved() {
        return false;
    }
    
    @Override
    public ChunkStatus getPersistedStatus() {
        return this.wrapped.getPersistedStatus();
    }
    
    @Override
    public void removeBlockEntity(final BlockPos pos) {
    }
    
    @Override
    public void markPosForPostprocessing(final BlockPos pos) {
    }
    
    @Override
    public void setBlockEntityNbt(final CompoundTag tag) {
    }
    
    @Override
    public CompoundTag getBlockEntityNbt(final BlockPos pos) {
        return this.wrapped.getBlockEntityNbt(pos);
    }
    
    @Override
    public CompoundTag getBlockEntityNbtForSaving(final BlockPos pos, final HolderLookup.Provider registries) {
        return this.wrapped.getBlockEntityNbtForSaving(pos, registries);
    }
    
    @Override
    public void findBlocks(final Predicate<BlockState> predicate, final BiConsumer<BlockPos, BlockState> output) {
        this.wrapped.findBlocks(predicate, output);
    }
    
    @Override
    public TickContainerAccess<Block> getBlockTicks() {
        return this.allowWrites ? this.wrapped.getBlockTicks() : BlackholeTickAccess.emptyContainer();
    }
    
    @Override
    public TickContainerAccess<Fluid> getFluidTicks() {
        return this.allowWrites ? this.wrapped.getFluidTicks() : BlackholeTickAccess.emptyContainer();
    }
    
    @Override
    public PackedTicks getTicksForSerialization(final long gameTime) {
        return this.wrapped.getTicksForSerialization(gameTime);
    }
    
    @Override
    public BlendingData getBlendingData() {
        return this.wrapped.getBlendingData();
    }
    
    @Override
    public CarvingMask getCarvingMask() {
        if (this.allowWrites) {
            return super.getCarvingMask();
        }
        throw Util.pauseInIde(new UnsupportedOperationException("Meaningless in this context"));
    }
    
    @Override
    public CarvingMask getOrCreateCarvingMask() {
        if (this.allowWrites) {
            return super.getOrCreateCarvingMask();
        }
        throw Util.pauseInIde(new UnsupportedOperationException("Meaningless in this context"));
    }
    
    public LevelChunk getWrapped() {
        return this.wrapped;
    }
    
    @Override
    public boolean isLightCorrect() {
        return this.wrapped.isLightCorrect();
    }
    
    @Override
    public void setLightCorrect(final boolean lightCorrect) {
        this.wrapped.setLightCorrect(lightCorrect);
    }
    
    @Override
    public void fillBiomesFromNoise(final BiomeResolver resolver, final Climate.Sampler sampler) {
        if (this.allowWrites) {
            this.wrapped.fillBiomesFromNoise(resolver, sampler);
        }
    }
    
    @Override
    public void initializeLightSources() {
        this.wrapped.initializeLightSources();
    }
    
    @Override
    public ChunkSkyLightSources getSkyLightSources() {
        return this.wrapped.getSkyLightSources();
    }
}
