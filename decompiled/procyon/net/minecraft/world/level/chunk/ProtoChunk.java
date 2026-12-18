// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import com.mojang.logging.LogUtils;
import net.minecraft.world.ticks.LevelChunkTicks;
import java.util.Collections;
import it.unimi.dsi.fastutil.shorts.ShortList;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import java.util.Map;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Iterator;
import java.util.Set;
import java.util.EnumSet;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.ticks.TickContainerAccess;
import com.google.common.collect.Lists;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.ProtoChunkTicks;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.nbt.CompoundTag;
import java.util.List;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.slf4j.Logger;

public class ProtoChunk extends ChunkAccess
{
    private static final Logger LOGGER;
    private volatile LevelLightEngine lightEngine;
    private volatile ChunkStatus status;
    private final List<CompoundTag> entities;
    private CarvingMask carvingMask;
    private BelowZeroRetrogen belowZeroRetrogen;
    private final ProtoChunkTicks<Block> blockTicks;
    private final ProtoChunkTicks<Fluid> fluidTicks;
    
    public ProtoChunk(final ChunkPos chunkPos, final UpgradeData upgradeData, final LevelHeightAccessor levelHeightAccessor, final PalettedContainerFactory containerFactory, final BlendingData blendingData) {
        this(chunkPos, upgradeData, null, new ProtoChunkTicks<Block>(), new ProtoChunkTicks<Fluid>(), levelHeightAccessor, containerFactory, blendingData);
    }
    
    public ProtoChunk(final ChunkPos chunkPos, final UpgradeData upgradeData, final LevelChunkSection[] sections, final ProtoChunkTicks<Block> blockTicks, final ProtoChunkTicks<Fluid> fluidTicks, final LevelHeightAccessor levelHeightAccessor, final PalettedContainerFactory containerFactory, final BlendingData blendingData) {
        super(chunkPos, upgradeData, levelHeightAccessor, containerFactory, 0L, sections, blendingData);
        this.status = ChunkStatus.EMPTY;
        this.entities = (List<CompoundTag>)Lists.newArrayList();
        this.blockTicks = blockTicks;
        this.fluidTicks = fluidTicks;
    }
    
    @Override
    public TickContainerAccess<Block> getBlockTicks() {
        return this.blockTicks;
    }
    
    @Override
    public TickContainerAccess<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }
    
    @Override
    public PackedTicks getTicksForSerialization(final long gameTime) {
        return new PackedTicks(this.blockTicks.pack(gameTime), this.fluidTicks.pack(gameTime));
    }
    
    @Override
    public final FluidState getFluidIfLoaded(final BlockPos pos) {
        return this.getFluidState(pos);
    }
    
    @Override
    public final BlockState getBlockStateIfLoaded(final BlockPos pos) {
        return this.getBlockState(pos);
    }
    
    @Override
    public BlockState getBlockState(final BlockPos pos) {
        return this.getBlockState(pos.getX(), pos.getY(), pos.getZ());
    }
    
    @Override
    public BlockState getBlockState(final int x, final int y, final int z) {
        if (this.isOutsideBuildHeight(y)) {
            return Blocks.VOID_AIR.defaultBlockState();
        }
        final LevelChunkSection section = this.getSection(this.getSectionIndex(y));
        return section.hasOnlyAir() ? Blocks.AIR.defaultBlockState() : section.getBlockState(x & 0xF, y & 0xF, z & 0xF);
    }
    
    @Override
    public FluidState getFluidState(final int x, final int y, final int z) {
        if (this.isOutsideBuildHeight(y)) {
            return Fluids.EMPTY.defaultFluidState();
        }
        final LevelChunkSection section = this.getSection(this.getSectionIndex(y));
        return section.hasOnlyAir() ? Fluids.EMPTY.defaultFluidState() : section.getFluidState(x & 0xF, y & 0xF, z & 0xF);
    }
    
    @Override
    public FluidState getFluidState(final BlockPos pos) {
        final int y = pos.getY();
        if (this.isOutsideBuildHeight(y)) {
            return Fluids.EMPTY.defaultFluidState();
        }
        final LevelChunkSection section = this.getSection(this.getSectionIndex(y));
        return section.hasOnlyAir() ? Fluids.EMPTY.defaultFluidState() : section.getFluidState(pos.getX() & 0xF, y & 0xF, pos.getZ() & 0xF);
    }
    
    @Override
    public BlockState setBlockState(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags) {
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        if (this.isOutsideBuildHeight(y)) {
            return Blocks.VOID_AIR.defaultBlockState();
        }
        final int sectionIndex = this.getSectionIndex(y);
        final LevelChunkSection section = this.getSection(sectionIndex);
        final boolean hasOnlyAir = section.hasOnlyAir();
        if (hasOnlyAir && state.is(Blocks.AIR)) {
            return state;
        }
        final int relativeBlockPosX = SectionPos.sectionRelative(x);
        final int relativeBlockPosY = SectionPos.sectionRelative(y);
        final int relativeBlockPosZ = SectionPos.sectionRelative(z);
        final BlockState blockState = section.setBlockState(relativeBlockPosX, relativeBlockPosY, relativeBlockPosZ, state);
        if (this.status.isOrAfter(ChunkStatus.INITIALIZE_LIGHT)) {
            final boolean hasOnlyAir2 = section.hasOnlyAir();
            if (hasOnlyAir2 != hasOnlyAir) {
                this.lightEngine.updateSectionStatus(pos, hasOnlyAir2);
            }
            if (LightEngine.hasDifferentLightProperties(blockState, state)) {
                this.lightEngine.checkBlock(pos);
            }
        }
        final EnumSet<Heightmap.Types> set = this.getPersistedStatus().heightmapsAfter();
        EnumSet<Heightmap.Types> set2 = null;
        for (final Heightmap.Types types : set) {
            final Heightmap heightmap = super.heightmaps.get(types);
            if (heightmap == null) {
                if (set2 == null) {
                    set2 = EnumSet.noneOf(Heightmap.Types.class);
                }
                set2.add(types);
            }
        }
        if (set2 != null) {
            Heightmap.primeHeightmaps(this, set2);
        }
        for (final Heightmap.Types typesx : set) {
            super.heightmaps.get(typesx).update(relativeBlockPosX, y, relativeBlockPosZ, state);
        }
        return blockState;
    }
    
    @Override
    public void setBlockEntity(final BlockEntity blockEntity) {
        super.pendingBlockEntities.remove(blockEntity.getBlockPos());
        super.blockEntities.put(blockEntity.getBlockPos(), blockEntity);
    }
    
    @Override
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return super.blockEntities.get(pos);
    }
    
    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return super.blockEntities;
    }
    
    public void addEntity(final CompoundTag tag) {
        this.entities.add(tag);
    }
    
    @Override
    public void addEntity(final Entity entity) {
        if (!entity.isPassenger()) {
            try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(entity.problemPath(), ProtoChunk.LOGGER)) {
                final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, entity.registryAccess());
                entity.save(tagValueOutput);
                this.addEntity(tagValueOutput.buildResult());
            }
        }
    }
    
    @Override
    public void setStartForStructure(final Structure structure, final StructureStart structureStart) {
        final BelowZeroRetrogen belowZeroRetrogen = this.getBelowZeroRetrogen();
        if (belowZeroRetrogen != null && structureStart.isValid()) {
            final BoundingBox boundingBox = structureStart.getBoundingBox();
            final LevelHeightAccessor heightAccessorForGeneration = this.getHeightAccessorForGeneration();
            if (boundingBox.minY() < heightAccessorForGeneration.getMinY() || boundingBox.maxY() > heightAccessorForGeneration.getMaxY()) {
                return;
            }
        }
        super.setStartForStructure(structure, structureStart);
    }
    
    public List<CompoundTag> getEntities() {
        return this.entities;
    }
    
    @Override
    public ChunkStatus getPersistedStatus() {
        return this.status;
    }
    
    public void setPersistedStatus(final ChunkStatus status) {
        this.status = status;
        if (this.belowZeroRetrogen != null && status.isOrAfter(this.belowZeroRetrogen.targetStatus())) {
            this.setBelowZeroRetrogen(null);
        }
        this.markUnsaved();
    }
    
    @Override
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z) {
        if (this.getHighestGeneratedStatus().isOrAfter(ChunkStatus.BIOMES)) {
            return super.getNoiseBiome(x, y, z);
        }
        throw new IllegalStateException("Asking for biomes before we have biomes");
    }
    
    public static short packOffsetCoordinates(final BlockPos pos) {
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        final int i = x & 0xF;
        final int i2 = y & 0xF;
        final int i3 = z & 0xF;
        return (short)(i | i2 << 4 | i3 << 8);
    }
    
    public static BlockPos unpackOffsetCoordinates(final short packedPos, final int yOffset, final ChunkPos chunkPos) {
        final int blockPosCoord = SectionPos.sectionToBlockCoord(chunkPos.x, packedPos & 0xF);
        final int blockPosCoord2 = SectionPos.sectionToBlockCoord(yOffset, packedPos >>> 4 & 0xF);
        final int blockPosCoord3 = SectionPos.sectionToBlockCoord(chunkPos.z, packedPos >>> 8 & 0xF);
        return new BlockPos(blockPosCoord, blockPosCoord2, blockPosCoord3);
    }
    
    @Override
    public void markPosForPostprocessing(final BlockPos pos) {
        if (!this.isOutsideBuildHeight(pos)) {
            ChunkAccess.getOrCreateOffsetList(super.postProcessing, this.getSectionIndex(pos.getY())).add(packOffsetCoordinates(pos));
        }
    }
    
    @Override
    public void addPackedPostProcess(final ShortList offsets, final int index) {
        ChunkAccess.getOrCreateOffsetList(super.postProcessing, index).addAll(offsets);
    }
    
    public Map<BlockPos, CompoundTag> getBlockEntityNbts() {
        return Collections.unmodifiableMap((Map<? extends BlockPos, ? extends CompoundTag>)super.pendingBlockEntities);
    }
    
    @Override
    public CompoundTag getBlockEntityNbtForSaving(final BlockPos pos, final HolderLookup.Provider registries) {
        final BlockEntity blockEntity = this.getBlockEntity(pos);
        return (blockEntity != null) ? blockEntity.saveWithFullMetadata(registries) : super.pendingBlockEntities.get(pos);
    }
    
    @Override
    public void removeBlockEntity(final BlockPos pos) {
        super.blockEntities.remove(pos);
        super.pendingBlockEntities.remove(pos);
    }
    
    public CarvingMask getCarvingMask() {
        return this.carvingMask;
    }
    
    public CarvingMask getOrCreateCarvingMask() {
        if (this.carvingMask == null) {
            this.carvingMask = new CarvingMask(this.getHeight(), this.getMinY());
        }
        return this.carvingMask;
    }
    
    public void setCarvingMask(final CarvingMask carvingMask) {
        this.carvingMask = carvingMask;
    }
    
    public void setLightEngine(final LevelLightEngine lightEngine) {
        this.lightEngine = lightEngine;
    }
    
    public void setBelowZeroRetrogen(final BelowZeroRetrogen belowZeroRetrogen) {
        this.belowZeroRetrogen = belowZeroRetrogen;
    }
    
    @Override
    public BelowZeroRetrogen getBelowZeroRetrogen() {
        return this.belowZeroRetrogen;
    }
    
    private static <T> LevelChunkTicks<T> unpackTicks(final ProtoChunkTicks<T> ticks) {
        return new LevelChunkTicks<T>(ticks.scheduledTicks());
    }
    
    public LevelChunkTicks<Block> unpackBlockTicks() {
        return unpackTicks(this.blockTicks);
    }
    
    public LevelChunkTicks<Fluid> unpackFluidTicks() {
        return unpackTicks(this.fluidTicks);
    }
    
    @Override
    public LevelHeightAccessor getHeightAccessorForGeneration() {
        return this.isUpgrading() ? BelowZeroRetrogen.UPGRADE_HEIGHT_ACCESSOR : this;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
