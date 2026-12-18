// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.world.ticks.SavedTick;
import java.util.List;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import com.mojang.logging.LogUtils;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.ReportedException;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import net.minecraft.util.Mth;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import java.util.function.Supplier;
import java.util.function.Function;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.TickContainerAccess;
import net.minecraft.core.Vec3i;
import java.util.function.Predicate;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import java.util.EnumSet;
import net.minecraft.SharedConstants;
import java.util.Collection;
import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEventListenerRegistry;
import net.minecraft.world.level.Level;
import net.minecraft.server.MinecraftServer;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine;
import net.minecraft.core.SectionPos;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import com.universeprojects.util.collection.maps.HeightmapEnum;
import com.universeprojects.util.secureseed.WorldgenCryptoRandom;
import ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray;
import org.bukkit.craftbukkit.persistence.DirtyCraftPersistentDataContainer;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Map;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.shorts.ShortList;
import it.unimi.dsi.fastutil.longs.LongSet;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk;
import net.minecraft.world.level.biome.BiomeManager;

public abstract class ChunkAccess implements BiomeManager.NoiseBiomeSource, LightChunk, StructureAccess, StarlightChunk
{
    public static final int NO_FILLED_SECTION = -1;
    private static final Logger LOGGER;
    private static final LongSet EMPTY_REFERENCE_SET;
    protected final ShortList[] postProcessing;
    private volatile boolean unsaved;
    private volatile boolean isLightCorrect;
    protected final ChunkPos chunkPos;
    public final long coordinateKey;
    public final int locX;
    public final int locZ;
    private long inhabitedTime;
    @Deprecated
    private BiomeGenerationSettings carverBiomeSettings;
    protected NoiseChunk noiseChunk;
    protected final UpgradeData upgradeData;
    protected BlendingData blendingData;
    public final Map<Heightmap.Types, Heightmap> heightmaps;
    private final Map<Structure, StructureStart> structureStarts;
    private final Map<Structure, LongSet> structuresRefences;
    protected final Map<BlockPos, CompoundTag> pendingBlockEntities;
    public final Map<BlockPos, BlockEntity> blockEntities;
    protected final LevelHeightAccessor levelHeightAccessor;
    public final LevelChunkSection[] sections;
    public final int sectionsLen;
    private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY;
    public DirtyCraftPersistentDataContainer persistentDataContainer;
    private volatile SWMRNibbleArray[] blockNibbles;
    private volatile SWMRNibbleArray[] skyNibbles;
    private volatile boolean[] skyEmptinessMap;
    private volatile boolean[] blockEmptinessMap;
    private boolean slimeChunk;
    private boolean hasComputedSlimeChunk;
    private final int minSection;
    private final int maxSection;
    public final int minBlockX;
    public final int minBlockZ;
    public final int maxBlockX;
    public final int maxBlockZ;
    public final int eightOffsetLocX;
    public final int eightOffsetLocZ;
    public final int regionX;
    public final int regionZ;
    private long lastMovementLoadTicket;
    
    public boolean isSlimeChunk() {
        if (!this.hasComputedSlimeChunk) {
            this.hasComputedSlimeChunk = true;
            this.slimeChunk = (WorldgenCryptoRandom.seedSlimeChunk(this.locX, this.locZ).nextInt(10) == 0);
        }
        return this.slimeChunk;
    }
    
    @Override
    public SWMRNibbleArray[] starlight$getBlockNibbles() {
        return this.blockNibbles;
    }
    
    @Override
    public void starlight$setBlockNibbles(final SWMRNibbleArray[] nibbles) {
        this.blockNibbles = nibbles;
    }
    
    @Override
    public SWMRNibbleArray[] starlight$getSkyNibbles() {
        return this.skyNibbles;
    }
    
    @Override
    public void starlight$setSkyNibbles(final SWMRNibbleArray[] nibbles) {
        this.skyNibbles = nibbles;
    }
    
    @Override
    public boolean[] starlight$getSkyEmptinessMap() {
        return this.skyEmptinessMap;
    }
    
    @Override
    public void starlight$setSkyEmptinessMap(final boolean[] emptinessMap) {
        this.skyEmptinessMap = emptinessMap;
    }
    
    @Override
    public boolean[] starlight$getBlockEmptinessMap() {
        return this.blockEmptinessMap;
    }
    
    @Override
    public void starlight$setBlockEmptinessMap(final boolean[] emptinessMap) {
        this.blockEmptinessMap = emptinessMap;
    }
    
    public ChunkAccess(final ChunkPos chunkPos, final UpgradeData upgradeData, final LevelHeightAccessor levelHeightAccessor, final PalettedContainerFactory containerFactory, final long inhabitedTime, final LevelChunkSection[] sections, final BlendingData blendingData) {
        this.heightmaps = new HeightmapEnum();
        this.structureStarts = new Object2ObjectArrayMap<Structure, StructureStart>();
        this.structuresRefences = new Object2ObjectArrayMap<Structure, LongSet>();
        this.pendingBlockEntities = (Map<BlockPos, CompoundTag>)Maps.newHashMap();
        this.blockEntities = new Object2ObjectOpenHashMap<BlockPos, BlockEntity>();
        this.persistentDataContainer = new DirtyCraftPersistentDataContainer(ChunkAccess.DATA_TYPE_REGISTRY);
        this.lastMovementLoadTicket = 0L;
        this.locX = chunkPos.x;
        this.locZ = chunkPos.z;
        this.chunkPos = chunkPos;
        this.coordinateKey = ChunkPos.asLong(this.locX, this.locZ);
        this.minBlockX = chunkPos.getMinBlockX();
        this.minBlockZ = chunkPos.getMinBlockZ();
        this.maxBlockX = chunkPos.getMaxBlockX();
        this.maxBlockZ = chunkPos.getMaxBlockZ();
        this.eightOffsetLocX = SectionPos.sectionToBlockCoord(this.locX, 8);
        this.eightOffsetLocZ = SectionPos.sectionToBlockCoord(this.locZ, 8);
        this.regionX = this.locX << 4;
        this.regionZ = this.locZ << 4;
        this.upgradeData = upgradeData;
        this.levelHeightAccessor = levelHeightAccessor;
        this.sections = new LevelChunkSection[levelHeightAccessor.getSectionsCount()];
        this.sectionsLen = this.sections.length;
        this.inhabitedTime = inhabitedTime;
        this.postProcessing = new ShortList[levelHeightAccessor.getSectionsCount()];
        this.blendingData = blendingData;
        if (sections != null) {
            if (this.sections.length == sections.length) {
                System.arraycopy(sections, 0, this.sections, 0, this.sections.length);
            }
            else {
                ChunkAccess.LOGGER.warn("Could not set level chunk sections, array length is {} instead of {}", (Object)sections.length, this.sections.length);
            }
        }
        this.replaceMissingSections(containerFactory, this.sections);
        if (!(this instanceof ImposterProtoChunk)) {
            this.starlight$setBlockNibbles(StarLightEngine.getFilledEmptyLight(levelHeightAccessor));
            this.starlight$setSkyNibbles(StarLightEngine.getFilledEmptyLight(levelHeightAccessor));
        }
        this.minSection = WorldUtil.getMinSection(levelHeightAccessor);
        this.maxSection = WorldUtil.getMaxSection(levelHeightAccessor);
    }
    
    public final boolean movementTicketNeedsUpdate() {
        return MinecraftServer.currentTick - this.lastMovementLoadTicket >= 100L;
    }
    
    public final void updatedMovementTicket() {
        this.lastMovementLoadTicket = MinecraftServer.currentTick;
    }
    
    private void replaceMissingSections(final PalettedContainerFactory containerFactory, final LevelChunkSection[] sections) {
        for (int i = 0; i < sections.length; ++i) {
            if (sections[i] == null) {
                sections[i] = new LevelChunkSection(containerFactory, (this.levelHeightAccessor instanceof Level) ? ((Level)this.levelHeightAccessor) : null, this.chunkPos, this.levelHeightAccessor.getSectionYFromSectionIndex(i));
            }
        }
    }
    
    public GameEventListenerRegistry getListenerRegistry(final int sectionY) {
        return GameEventListenerRegistry.NOOP;
    }
    
    public abstract BlockState getBlockState(final int p0, final int p1, final int p2);
    
    public abstract FluidState getFluidState(final int p0, final int p1, final int p2);
    
    public BlockState setBlockState(final BlockPos pos, final BlockState state) {
        return this.setBlockState(pos, state, 3);
    }
    
    public abstract BlockState setBlockState(final BlockPos p0, final BlockState p1, @Block.UpdateFlags final int p2);
    
    public abstract void setBlockEntity(final BlockEntity p0);
    
    public abstract void addEntity(final Entity p0);
    
    public int getHighestFilledSectionIndex() {
        final LevelChunkSection[] sections = this.getSections();
        for (int i = sections.length - 1; i >= 0; --i) {
            final LevelChunkSection levelChunkSection = sections[i];
            if (!levelChunkSection.hasOnlyAir()) {
                return i;
            }
        }
        return -1;
    }
    
    @Deprecated(forRemoval = true)
    public int getHighestSectionPosition() {
        final int highestFilledSectionIndex = this.getHighestFilledSectionIndex();
        return (highestFilledSectionIndex == -1) ? this.getMinY() : SectionPos.sectionToBlockCoord(this.getSectionYFromSectionIndex(highestFilledSectionIndex));
    }
    
    public Set<BlockPos> getBlockEntitiesPos() {
        final Set<BlockPos> set = (Set<BlockPos>)Sets.newHashSet((Iterable<?>)this.pendingBlockEntities.keySet());
        set.addAll(this.blockEntities.keySet());
        return set;
    }
    
    public LevelChunkSection[] getSections() {
        return this.sections;
    }
    
    public LevelChunkSection getSection(final int index) {
        return this.getSections()[index];
    }
    
    public Collection<Map.Entry<Heightmap.Types, Heightmap>> getHeightmaps() {
        return this.heightmaps.entrySet();
    }
    
    public void setHeightmap(final Heightmap.Types type, final long[] data) {
        this.getOrCreateHeightmapUnprimed(type).setRawData(this, type, data);
    }
    
    public Heightmap getOrCreateHeightmapUnprimed(final Heightmap.Types type) {
        return this.heightmaps.computeIfAbsent(type, absentType -> new Heightmap(this, absentType));
    }
    
    public boolean hasPrimedHeightmap(final Heightmap.Types type) {
        return this.heightmaps.get(type) != null;
    }
    
    public int getHeight(final Heightmap.Types type, final int x, final int z) {
        Heightmap heightmap = this.heightmaps.get(type);
        if (heightmap == null) {
            if (SharedConstants.IS_RUNNING_IN_IDE && this instanceof LevelChunk) {
                ChunkAccess.LOGGER.error("Unprimed heightmap: {} {} {}", type, x, z);
            }
            Heightmap.primeHeightmaps(this, EnumSet.of(type));
            heightmap = this.heightmaps.get(type);
        }
        return heightmap.getFirstAvailable(x & 0xF, z & 0xF) - 1;
    }
    
    public ChunkPos getPos() {
        return this.chunkPos;
    }
    
    @Override
    public StructureStart getStartForStructure(final Structure structure) {
        return this.structureStarts.get(structure);
    }
    
    @Override
    public void setStartForStructure(final Structure structure, final StructureStart structureStart) {
        this.structureStarts.put(structure, structureStart);
        this.markUnsaved();
    }
    
    public Map<Structure, StructureStart> getAllStarts() {
        return this.structureStarts;
    }
    
    public void setAllStarts(final Map<Structure, StructureStart> structureStarts) {
        this.structureStarts.clear();
        this.structureStarts.putAll(structureStarts);
        this.markUnsaved();
    }
    
    @Override
    public LongSet getReferencesForStructure(final Structure structure) {
        return this.structuresRefences.getOrDefault(structure, ChunkAccess.EMPTY_REFERENCE_SET);
    }
    
    @Override
    public void addReferenceForStructure(final Structure structure, final long reference) {
        this.structuresRefences.computeIfAbsent(structure, key -> new LongArraySet()).add(reference);
        this.markUnsaved();
    }
    
    @Override
    public Map<Structure, LongSet> getAllReferences() {
        return this.structuresRefences;
    }
    
    @Override
    public void setAllReferences(final Map<Structure, LongSet> structureReferencesMap) {
        this.structuresRefences.clear();
        this.structuresRefences.putAll(structureReferencesMap);
        this.markUnsaved();
    }
    
    public boolean isYSpaceEmpty(int startY, int endY) {
        if (startY < this.getMinY()) {
            startY = this.getMinY();
        }
        if (endY > this.getMaxY()) {
            endY = this.getMaxY();
        }
        for (int i = startY; i <= endY; i += 16) {
            if (!this.getSection(this.getSectionIndex(i)).hasOnlyAir()) {
                return false;
            }
        }
        return true;
    }
    
    public void markUnsaved() {
        this.unsaved = true;
    }
    
    public boolean tryMarkSaved() {
        if (this.unsaved) {
            this.unsaved = false;
            this.persistentDataContainer.dirty(false);
            return true;
        }
        return false;
    }
    
    public boolean isUnsaved() {
        return this.unsaved || this.persistentDataContainer.dirty();
    }
    
    public abstract ChunkStatus getPersistedStatus();
    
    public ChunkStatus getHighestGeneratedStatus() {
        final ChunkStatus persistedStatus = this.getPersistedStatus();
        final BelowZeroRetrogen belowZeroRetrogen = this.getBelowZeroRetrogen();
        if (belowZeroRetrogen != null) {
            final ChunkStatus chunkStatus = belowZeroRetrogen.targetStatus();
            return ChunkStatus.max(chunkStatus, persistedStatus);
        }
        return persistedStatus;
    }
    
    public abstract void removeBlockEntity(final BlockPos p0);
    
    public void markPosForPostprocessing(final BlockPos pos) {
        if (!UniverseConfig.disableUnsupportedPostProcessingWarning) {
            ChunkAccess.LOGGER.warn("Trying to mark a block for PostProcessing @ {}, but this operation is not supported.", pos);
        }
    }
    
    public ShortList[] getPostProcessing() {
        return this.postProcessing;
    }
    
    public void addPackedPostProcess(final ShortList offsets, final int index) {
        getOrCreateOffsetList(this.getPostProcessing(), index).addAll(offsets);
    }
    
    public void setBlockEntityNbt(final CompoundTag tag) {
        final BlockPos posFromTag = BlockEntity.getPosFromTag(this.chunkPos, tag);
        if (!this.blockEntities.containsKey(posFromTag)) {
            this.pendingBlockEntities.put(posFromTag, tag);
        }
    }
    
    public CompoundTag getBlockEntityNbt(final BlockPos pos) {
        return this.pendingBlockEntities.get(pos);
    }
    
    public abstract CompoundTag getBlockEntityNbtForSaving(final BlockPos p0, final HolderLookup.Provider p1);
    
    @Override
    public final void findBlockLightSources(final BiConsumer<BlockPos, BlockState> output) {
        this.findBlocks(state -> state.getLightEmission() != 0, output);
    }
    
    public void findBlocks(final Predicate<BlockState> predicate, final BiConsumer<BlockPos, BlockState> output) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int sectionY = this.getMinSectionY(); sectionY <= this.getMaxSectionY(); ++sectionY) {
            final LevelChunkSection section = this.getSection(this.getSectionIndexFromSectionY(sectionY));
            if (section.maybeHas(predicate)) {
                final BlockPos blockPos = SectionPos.of(this.chunkPos, sectionY).origin();
                for (int i = 0; i < 16; ++i) {
                    for (int i2 = 0; i2 < 16; ++i2) {
                        for (int i3 = 0; i3 < 16; ++i3) {
                            final BlockState blockState = section.getBlockState(i3, i, i2);
                            if (predicate.test(blockState)) {
                                output.accept(mutableBlockPos.setWithOffset(blockPos, i3, i, i2), blockState);
                            }
                        }
                    }
                }
            }
        }
    }
    
    public abstract TickContainerAccess<Block> getBlockTicks();
    
    public abstract TickContainerAccess<Fluid> getFluidTicks();
    
    public boolean canBeSerialized() {
        return true;
    }
    
    public abstract PackedTicks getTicksForSerialization(final long p0);
    
    public UpgradeData getUpgradeData() {
        return this.upgradeData;
    }
    
    public boolean isOldNoiseGeneration() {
        return this.blendingData != null;
    }
    
    public BlendingData getBlendingData() {
        return this.blendingData;
    }
    
    public long getInhabitedTime() {
        return this.inhabitedTime;
    }
    
    public void incrementInhabitedTime(final long amount) {
        this.inhabitedTime += amount;
    }
    
    public void setInhabitedTime(final long inhabitedTime) {
        this.inhabitedTime = inhabitedTime;
    }
    
    public static ShortList getOrCreateOffsetList(final ShortList[] packedPositions, final int index) {
        ShortList list = packedPositions[index];
        if (list == null) {
            list = (ShortList)new ShortArrayList();
            packedPositions[index] = list;
        }
        return list;
    }
    
    public boolean isLightCorrect() {
        return this.isLightCorrect;
    }
    
    public void setLightCorrect(final boolean lightCorrect) {
        this.isLightCorrect = lightCorrect;
        this.markUnsaved();
    }
    
    @Override
    public int getMinY() {
        return this.levelHeightAccessor.getMinY();
    }
    
    @Override
    public int getHeight() {
        return this.levelHeightAccessor.getHeight();
    }
    
    public NoiseChunk getOrCreateNoiseChunk(final Function<ChunkAccess, NoiseChunk> noiseChunkCreator) {
        if (this.noiseChunk == null) {
            this.noiseChunk = noiseChunkCreator.apply(this);
        }
        return this.noiseChunk;
    }
    
    @Deprecated
    public BiomeGenerationSettings carverBiome(final Supplier<BiomeGenerationSettings> caverBiomeSettingsSupplier) {
        if (this.carverBiomeSettings == null) {
            this.carverBiomeSettings = caverBiomeSettingsSupplier.get();
        }
        return this.carverBiomeSettings;
    }
    
    @Override
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z) {
        int sectionY = (y >> 2) - this.minSection;
        int rel = y & 0x3;
        final LevelChunkSection[] sections = this.sections;
        if (sectionY < 0) {
            sectionY = 0;
            rel = 0;
        }
        else if (sectionY >= sections.length) {
            sectionY = sections.length - 1;
            rel = 3;
        }
        return sections[sectionY].getNoiseBiome(x & 0x3, rel, z & 0x3);
    }
    
    public void setBiome(final int x, final int y, final int z, final Holder<Biome> biome) {
        try {
            final int minY = QuartPos.fromBlock(this.getMinY());
            final int maxY = minY + QuartPos.fromBlock(this.getHeight()) - 1;
            final int clampedY = Mth.clamp(y, minY, maxY);
            final int sectionIndex = this.getSectionIndex(QuartPos.toBlock(clampedY));
            this.sections[sectionIndex].setBiome(x & 0x3, clampedY & 0x3, z & 0x3, biome);
        }
        catch (final Throwable throwable) {
            final CrashReport report = CrashReport.forThrowable(throwable, "Setting biome");
            final CrashReportCategory reportCategory = report.addCategory("Biome being set");
            reportCategory.setDetail("Location", () -> CrashReportCategory.formatLocation(this, x, y, z));
            throw new ReportedException(report);
        }
    }
    
    public void fillBiomesFromNoise(final BiomeResolver resolver, final Climate.Sampler sampler) {
        final ChunkPos pos = this.getPos();
        final int quartPosMinX = QuartPos.fromBlock(pos.getMinBlockX());
        final int quartPosMinZ = QuartPos.fromBlock(pos.getMinBlockZ());
        final LevelHeightAccessor heightAccessorForGeneration = this.getHeightAccessorForGeneration();
        for (int sectionY = heightAccessorForGeneration.getMinSectionY(); sectionY <= heightAccessorForGeneration.getMaxSectionY(); ++sectionY) {
            final LevelChunkSection section = this.getSection(this.getSectionIndexFromSectionY(sectionY));
            final int quartPosY = QuartPos.fromSection(sectionY);
            section.fillBiomesFromNoise(resolver, sampler, quartPosMinX, quartPosY, quartPosMinZ);
        }
    }
    
    public boolean hasAnyStructureReferences() {
        return !this.getAllReferences().isEmpty();
    }
    
    public BelowZeroRetrogen getBelowZeroRetrogen() {
        return null;
    }
    
    public boolean isUpgrading() {
        return this.getBelowZeroRetrogen() != null;
    }
    
    public LevelHeightAccessor getHeightAccessorForGeneration() {
        return this;
    }
    
    public void initializeLightSources() {
    }
    
    @Override
    public ChunkSkyLightSources getSkyLightSources() {
        return null;
    }
    
    public static ProblemReporter.PathElement problemPath(final ChunkPos pos) {
        return new ChunkPathElement(pos);
    }
    
    public ProblemReporter.PathElement problemPath() {
        return problemPath(this.getPos());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        EMPTY_REFERENCE_SET = new LongOpenHashSet();
        DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
    }
    
    record ChunkPathElement(ChunkPos pos) implements ProblemReporter.PathElement {
        @Override
        public String get() {
            return "chunk@" + String.valueOf(this.pos);
        }
    }
    
    record PackedTicks(List<SavedTick<Block>> blocks, List<SavedTick<Fluid>> fluids) {}
}
