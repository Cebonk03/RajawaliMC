// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import java.util.AbstractList;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtException;
import net.minecraft.SharedConstants;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.ShortTag;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import net.minecraft.core.RegistryAccess;
import com.google.common.collect.Maps;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.Optionull;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import java.util.Set;
import java.util.EnumSet;
import net.minecraft.world.ticks.ProtoChunkTicks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray;
import ca.spottedleaf.moonrise.common.util.MixinWorkarounds;
import ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.world.level.chunk.ProtoChunk;
import java.util.Iterator;
import java.util.Optional;
import ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import java.util.function.Supplier;
import java.util.Objects;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.stream.Stream;
import java.util.function.Function;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import net.minecraft.nbt.ListTag;
import java.util.EnumMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.nbt.NbtUtils;
import org.slf4j.Logger;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.SavedTick;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import java.util.List;
import it.unimi.dsi.fastutil.shorts.ShortList;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Map;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.PalettedContainerFactory;

record SerializableChunkData(PalettedContainerFactory containerFactory, ChunkPos chunkPos, int minSectionY, long lastUpdateTime, long inhabitedTime, ChunkStatus chunkStatus, BlendingData.Packed blendingData, BelowZeroRetrogen belowZeroRetrogen, UpgradeData upgradeData, long[] carvingMask, Map<Heightmap.Types, long[]> heightmaps, ChunkAccess.PackedTicks packedTicks, ShortList[] postProcessingSections, boolean lightCorrect, List<SectionData> sectionData, List<CompoundTag> entities, List<CompoundTag> blockEntities, CompoundTag structureData, Tag persistentDataContainer) {
    private static final Codec<List<SavedTick<Block>>> BLOCK_TICKS_CODEC;
    private static final Codec<List<SavedTick<Fluid>>> FLUID_TICKS_CODEC;
    private static final Logger LOGGER;
    private static final String TAG_UPGRADE_DATA = "UpgradeData";
    private static final String BLOCK_TICKS_TAG = "block_ticks";
    private static final String FLUID_TICKS_TAG = "fluid_ticks";
    public static final String X_POS_TAG = "xPos";
    public static final String Z_POS_TAG = "zPos";
    public static final String HEIGHTMAPS_TAG = "Heightmaps";
    public static final String IS_LIGHT_ON_TAG = "isLightOn";
    public static final String SECTIONS_TAG = "sections";
    public static final String BLOCK_LIGHT_TAG = "BlockLight";
    public static final String SKY_LIGHT_TAG = "SkyLight";
    private static final int CURRENT_DATA_VERSION;
    private static final boolean JUST_CORRUPT_IT;
    
    public static ChunkPos getChunkCoordinate(final CompoundTag chunkData) {
        final int dataVersion = NbtUtils.getDataVersion(chunkData);
        if (dataVersion < 2842) {
            final CompoundTag levelData = chunkData.getCompoundOrEmpty("Level");
            return new ChunkPos(levelData.getIntOr("xPos", 0), levelData.getIntOr("zPos", 0));
        }
        return new ChunkPos(chunkData.getIntOr("xPos", 0), chunkData.getIntOr("zPos", 0));
    }
    
    public static long getLastWorldSaveTime(final CompoundTag chunkData) {
        final int dataVersion = NbtUtils.getDataVersion(chunkData);
        if (dataVersion < 2842) {
            final CompoundTag levelData = chunkData.getCompoundOrEmpty("Level");
            return levelData.getLongOr("LastUpdate", 0L);
        }
        return chunkData.getLongOr("LastUpdate", 0L);
    }
    
    public static SerializableChunkData parse(final LevelHeightAccessor level, final PalettedContainerFactory containerFactory, final CompoundTag tag) {
        final ServerLevel serverLevel = (ServerLevel)level;
        if (tag.getString("Status").isEmpty()) {
            return null;
        }
        tag.getInt("DataVersion").ifPresent(dataVersion -> {
            if (!SerializableChunkData.JUST_CORRUPT_IT && dataVersion > SerializableChunkData.CURRENT_DATA_VERSION) {
                new RuntimeException("Server attempted to load chunk saved with newer version of minecraft! " + dataVersion + " > " + SerializableChunkData.CURRENT_DATA_VERSION).printStackTrace();
                System.exit(1);
            }
            return;
        });
        final ChunkPos chunkPos = new ChunkPos(tag.getIntOr("xPos", 0), tag.getIntOr("zPos", 0));
        final long longOr = tag.getLongOr("LastUpdate", 0L);
        final long longOr2 = tag.getLongOr("InhabitedTime", 0L);
        final ChunkStatus chunkStatus = tag.read("Status", ChunkStatus.CODEC).orElse(ChunkStatus.EMPTY);
        final UpgradeData upgradeData = tag.getCompound("UpgradeData").map(compoundTag1 -> new UpgradeData(compoundTag1, level)).orElse(UpgradeData.EMPTY);
        final boolean booleanOr = chunkStatus.isOrAfter(ChunkStatus.LIGHT) && tag.get("isLightOn") != null && tag.getIntOr("starlight.light_version", -1) == 10;
        final BlendingData.Packed packed = tag.read("blending_data", BlendingData.Packed.CODEC).orElse(null);
        final BelowZeroRetrogen belowZeroRetrogen = tag.read("below_zero_retrogen", BelowZeroRetrogen.CODEC).orElse(null);
        final long[] longs = tag.getLongArray("carving_mask").orElse(null);
        final Map<Heightmap.Types, long[]> map = new EnumMap<Heightmap.Types, long[]>(Heightmap.Types.class);
        tag.getCompound("Heightmaps").ifPresent(compoundTag1 -> {
            chunkStatus.heightmapsAfter().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Heightmap.Types types = iterator.next();
                compoundTag1.getLongArray(types.getSerializationKey()).ifPresent(longs1 -> map.put(types, longs1));
            }
            return;
        });
        final List<SavedTick<Block>> list = SavedTick.filterTickListForChunk(tag.read("block_ticks", SerializableChunkData.BLOCK_TICKS_CODEC).orElse(List.of()), chunkPos);
        final List<SavedTick<Fluid>> list2 = SavedTick.filterTickListForChunk(tag.read("fluid_ticks", SerializableChunkData.FLUID_TICKS_CODEC).orElse(List.of()), chunkPos);
        final ChunkAccess.PackedTicks packedTicks = new ChunkAccess.PackedTicks(list, list2);
        final ListTag listOrEmpty = tag.getListOrEmpty("PostProcessing");
        final ShortList[] lists = new ShortList[listOrEmpty.size()];
        for (int i = 0; i < listOrEmpty.size(); ++i) {
            final ListTag listTag = listOrEmpty.getList(i).orElse(null);
            if (listTag != null && !listTag.isEmpty()) {
                final ShortList list3 = (ShortList)new ShortArrayList(listTag.size());
                for (int i2 = 0; i2 < listTag.size(); ++i2) {
                    list3.add(listTag.getShortOr(i2, (short)0));
                }
                lists[i] = list3;
            }
        }
        final List<CompoundTag> list4 = tag.getList("entities").stream().flatMap((Function<? super ListTag, ? extends Stream<? extends CompoundTag>>)ListTag::compoundStream).toList();
        final List<CompoundTag> list5 = tag.getList("block_entities").stream().flatMap((Function<? super ListTag, ? extends Stream<? extends CompoundTag>>)ListTag::compoundStream).toList();
        final CompoundTag compoundOrEmpty = tag.getCompoundOrEmpty("structures");
        final ListTag listOrEmpty2 = tag.getListOrEmpty("sections");
        final List<SectionData> list6 = new ArrayList<SectionData>(listOrEmpty2.size());
        final Codec<PalettedContainer<Holder<Biome>>> codec = containerFactory.biomeContainerRWCodec();
        final Codec<PalettedContainer<BlockState>> codec2 = containerFactory.blockStatesContainerCodec();
        for (int i3 = 0; i3 < listOrEmpty2.size(); ++i3) {
            final Optional<CompoundTag> compound = listOrEmpty2.getCompound(i3);
            if (!compound.isEmpty()) {
                final CompoundTag sectionData;
                final CompoundTag compoundTag = sectionData = compound.get();
                final int byteOr = compoundTag.getByteOr("Y", (byte)0);
                LevelChunkSection levelChunkSection;
                if (byteOr >= level.getMinSectionY() && byteOr <= level.getMaxSectionY()) {
                    final BlockState[] presetBlockStates = serverLevel.chunkPacketBlockController.getPresetBlockStates(serverLevel, chunkPos, byteOr);
                    final Codec<PalettedContainer<BlockState>> blockStateCodec = (presetBlockStates == null) ? codec2 : PalettedContainer.codecRW(BlockState.CODEC, containerFactory.blockStatesStrategy(), Blocks.AIR.defaultBlockState(), presetBlockStates);
                    final Optional<Object> map2 = compoundTag.getCompound("block_states").map(compoundTag1 -> blockStateCodec.parse(NbtOps.INSTANCE, compoundTag1).promotePartial(string -> logErrors(chunkPos, byteOr, string)).getOrThrow(ChunkReadException::new));
                    Objects.requireNonNull(containerFactory);
                    final PalettedContainer<BlockState> palettedContainer = (PalettedContainer<BlockState>)map2.orElseGet(containerFactory::createForBlockStates);
                    final Optional<Object> map3 = compoundTag.getCompound("biomes").map(compoundTag1 -> codec.parse(NbtOps.INSTANCE, compoundTag1).promotePartial(string -> logErrors(chunkPos, byteOr, string)).getOrThrow(ChunkReadException::new));
                    Objects.requireNonNull(containerFactory);
                    final PalettedContainer<Holder<Biome>> palettedContainerRo = (PalettedContainer<Holder<Biome>>)map3.orElseGet(containerFactory::createForBiomes);
                    levelChunkSection = new LevelChunkSection(palettedContainer, palettedContainerRo);
                }
                else {
                    levelChunkSection = null;
                }
                final DataLayer dataLayer = compoundTag.getByteArray("BlockLight").map((Function<? super byte[], ? extends DataLayer>)DataLayer::new).orElse(null);
                final DataLayer dataLayer2 = compoundTag.getByteArray("SkyLight").map((Function<? super byte[], ? extends DataLayer>)DataLayer::new).orElse(null);
                final SectionData serializableChunkData = new SectionData(byteOr, levelChunkSection, dataLayer, dataLayer2);
                if (sectionData.contains("starlight.blocklight_state")) {
                    serializableChunkData.starlight$setBlockLightState(sectionData.getIntOr("starlight.blocklight_state", 0));
                }
                if (sectionData.contains("starlight.skylight_state")) {
                    serializableChunkData.starlight$setSkyLightState(sectionData.getIntOr("starlight.skylight_state", 0));
                }
                list6.add(serializableChunkData);
            }
        }
        return new SerializableChunkData(containerFactory, chunkPos, level.getMinSectionY(), longOr, longOr2, chunkStatus, packed, belowZeroRetrogen, upgradeData, longs, map, packedTicks, lists, booleanOr, list6, list4, list5, compoundOrEmpty, tag.get("ChunkBukkitValues"));
    }
    
    private ProtoChunk loadStarlightLightData(final ServerLevel world, final ProtoChunk ret) {
        final boolean hasSkyLight = world.dimensionType().hasSkyLight();
        final int minSection = WorldUtil.getMinLightSection(world);
        final SWMRNibbleArray[] blockNibbles = StarLightEngine.getFilledEmptyLight(world);
        final SWMRNibbleArray[] skyNibbles = StarLightEngine.getFilledEmptyLight(world);
        if (!this.lightCorrect) {
            ret.starlight$setBlockNibbles(blockNibbles);
            ret.starlight$setSkyNibbles(skyNibbles);
            return ret;
        }
        try {
            for (final SectionData sectionData : this.sectionData) {
                final int y = sectionData.y();
                final DataLayer blockLight = sectionData.blockLight();
                final DataLayer skyLight = sectionData.skyLight();
                final int blockState = sectionData.starlight$getBlockLightState();
                final int skyState = sectionData.starlight$getSkyLightState();
                if (blockState >= 0) {
                    if (blockLight != null) {
                        blockNibbles[y - minSection] = new SWMRNibbleArray(MixinWorkarounds.clone(blockLight.getData()), blockState);
                    }
                    else {
                        blockNibbles[y - minSection] = new SWMRNibbleArray(null, blockState);
                    }
                }
                if (skyState >= 0 && hasSkyLight) {
                    if (skyLight != null) {
                        skyNibbles[y - minSection] = new SWMRNibbleArray(MixinWorkarounds.clone(skyLight.getData()), skyState);
                    }
                    else {
                        skyNibbles[y - minSection] = new SWMRNibbleArray(null, skyState);
                    }
                }
            }
            ret.starlight$setBlockNibbles(blockNibbles);
            ret.starlight$setSkyNibbles(skyNibbles);
        }
        catch (final Throwable thr) {
            ret.setLightCorrect(false);
            SerializableChunkData.LOGGER.error("Failed to parse light data for chunk " + String.valueOf(ret.getPos()) + " in world '" + WorldUtil.getWorldName(world), thr);
        }
        return ret;
    }
    
    public ProtoChunk read(final ServerLevel level, final PoiManager poiManager, final RegionStorageInfo regionStorageInfo, final ChunkPos pos) {
        if (!Objects.equals(pos, this.chunkPos)) {
            SerializableChunkData.LOGGER.error("Chunk file at {} is in the wrong location; relocating. (Expected {}, got {})", pos, pos, this.chunkPos);
            level.getServer().reportMisplacedChunk(this.chunkPos, pos, regionStorageInfo);
        }
        final int sectionsCount = level.getSectionsCount();
        final LevelChunkSection[] levelChunkSections = new LevelChunkSection[sectionsCount];
        final boolean hasSkyLight = level.dimensionType().hasSkyLight();
        final ChunkSource chunkSource = level.getChunkSource();
        final LevelLightEngine lightEngine = chunkSource.getLightEngine();
        final PalettedContainerFactory palettedContainerFactory = level.palettedContainerFactory();
        boolean flag = false;
        for (final SectionData sectionData : this.sectionData) {
            final SectionPos sectionPos = SectionPos.of(pos, sectionData.y);
            if (sectionData.chunkSection != null) {
                levelChunkSections[level.getSectionIndexFromSectionY(sectionData.y)] = sectionData.chunkSection;
            }
            final boolean flag2 = sectionData.blockLight != null;
            final boolean flag3 = hasSkyLight && sectionData.skyLight != null;
            if (flag2 || flag3) {
                if (!flag) {
                    lightEngine.retainData(pos, true);
                    flag = true;
                }
                if (flag2) {
                    lightEngine.queueSectionData(LightLayer.BLOCK, sectionPos, sectionData.blockLight);
                }
                if (!flag3) {
                    continue;
                }
                lightEngine.queueSectionData(LightLayer.SKY, sectionPos, sectionData.skyLight);
            }
        }
        final ChunkType chunkType = this.chunkStatus.getChunkType();
        ChunkAccess chunkAccess;
        if (chunkType == ChunkType.LEVELCHUNK) {
            final LevelChunkTicks<Block> levelChunkTicks = new LevelChunkTicks<Block>(this.packedTicks.blocks());
            final LevelChunkTicks<Fluid> levelChunkTicks2 = new LevelChunkTicks<Fluid>(this.packedTicks.fluids());
            chunkAccess = new LevelChunk(level.getLevel(), pos, this.upgradeData, levelChunkTicks, levelChunkTicks2, this.inhabitedTime, levelChunkSections, postLoadChunk(level, this.entities, this.blockEntities), BlendingData.unpack(this.blendingData));
        }
        else {
            final ProtoChunkTicks<Block> protoChunkTicks = ProtoChunkTicks.load(this.packedTicks.blocks());
            final ProtoChunkTicks<Fluid> protoChunkTicks2 = ProtoChunkTicks.load(this.packedTicks.fluids());
            final ProtoChunk protoChunk = (ProtoChunk)(chunkAccess = new ProtoChunk(pos, this.upgradeData, levelChunkSections, protoChunkTicks, protoChunkTicks2, level, palettedContainerFactory, BlendingData.unpack(this.blendingData)));
            protoChunk.setInhabitedTime(this.inhabitedTime);
            if (this.belowZeroRetrogen != null) {
                protoChunk.setBelowZeroRetrogen(this.belowZeroRetrogen);
            }
            protoChunk.setPersistedStatus(this.chunkStatus);
            if (this.chunkStatus.isOrAfter(ChunkStatus.INITIALIZE_LIGHT)) {
                protoChunk.setLightEngine(lightEngine);
            }
        }
        final Tag persistentDataContainer = this.persistentDataContainer;
        if (persistentDataContainer instanceof final CompoundTag compoundTag) {
            chunkAccess.persistentDataContainer.putAll(compoundTag);
        }
        chunkAccess.setLightCorrect(this.lightCorrect);
        final EnumSet<Heightmap.Types> set = EnumSet.noneOf(Heightmap.Types.class);
        for (final Heightmap.Types types : chunkAccess.getPersistedStatus().heightmapsAfter()) {
            final long[] longs = this.heightmaps.get(types);
            if (longs != null) {
                chunkAccess.setHeightmap(types, longs);
            }
            else {
                set.add(types);
            }
        }
        Heightmap.primeHeightmaps(chunkAccess, set);
        chunkAccess.setAllStarts(unpackStructureStart(StructurePieceSerializationContext.fromLevel(level), this.structureData, level.getSeed()));
        chunkAccess.setAllReferences(unpackStructureReferences(level.registryAccess(), pos, this.structureData));
        for (int i = 0; i < this.postProcessingSections.length; ++i) {
            final ShortList list = this.postProcessingSections[i];
            if (list != null) {
                chunkAccess.addPackedPostProcess(list, i);
            }
        }
        if (chunkType == ChunkType.LEVELCHUNK) {
            return this.loadStarlightLightData(level, new ImposterProtoChunk((LevelChunk)chunkAccess, false));
        }
        final ProtoChunk protoChunk2 = (ProtoChunk)chunkAccess;
        for (final CompoundTag compoundTag2 : this.entities) {
            protoChunk2.addEntity(compoundTag2);
        }
        for (final CompoundTag compoundTag2 : this.blockEntities) {
            protoChunk2.setBlockEntityNbt(compoundTag2);
        }
        if (this.carvingMask != null) {
            protoChunk2.setCarvingMask(new CarvingMask(this.carvingMask, chunkAccess.getMinY()));
        }
        return this.loadStarlightLightData(level, protoChunk2);
    }
    
    private static void logErrors(final ChunkPos chunkPos, final int sectionY, final String error) {
        SerializableChunkData.LOGGER.error("Recoverable errors when loading section [{}, {}, {}]: {}", chunkPos.x, sectionY, chunkPos.z, error);
    }
    
    public static SerializableChunkData copyOf(final ServerLevel level, final ChunkAccess chunk) {
        if (!chunk.canBeSerialized()) {
            throw new IllegalArgumentException("Chunk can't be serialized: " + String.valueOf(chunk));
        }
        final ChunkPos pos = chunk.getPos();
        final int minLightSection = WorldUtil.getMinLightSection(level);
        final int maxLightSection = WorldUtil.getMaxLightSection(level);
        final int minBlockSection = WorldUtil.getMinSection(level);
        final int expectedSectionCount = maxLightSection - minLightSection + 1;
        final List<SectionData> list = new ArrayList<SectionData>(expectedSectionCount);
        final LevelChunkSection[] chunkSections = chunk.getSections();
        final SWMRNibbleArray[] blockNibbles = chunk.starlight$getBlockNibbles();
        final SWMRNibbleArray[] skyNibbles = chunk.starlight$getSkyNibbles();
        for (int lightSection = minLightSection; lightSection <= maxLightSection; ++lightSection) {
            final int lightSectionIdx = lightSection - minLightSection;
            final int blockSectionIdx = lightSection - minBlockSection;
            final LevelChunkSection chunkSection = (blockSectionIdx >= 0 && blockSectionIdx < chunkSections.length) ? chunkSections[blockSectionIdx].copy() : null;
            final SWMRNibbleArray.SaveState blockNibble = blockNibbles[lightSectionIdx].getSaveState();
            final SWMRNibbleArray.SaveState skyNibble = skyNibbles[lightSectionIdx].getSaveState();
            if (chunkSection != null || blockNibble != null || skyNibble != null) {
                final SectionData sectionData = new SectionData(lightSection, chunkSection, (blockNibble == null) ? null : ((blockNibble.data == null) ? null : new DataLayer(blockNibble.data)), (skyNibble == null) ? null : ((skyNibble.data == null) ? null : new DataLayer(skyNibble.data)));
                if (blockNibble != null) {
                    sectionData.starlight$setBlockLightState(blockNibble.state);
                }
                if (skyNibble != null) {
                    sectionData.starlight$setSkyLightState(skyNibble.state);
                }
                list.add(sectionData);
            }
        }
        final Set<BlockPos> blockEntitiesPos = chunk.getBlockEntitiesPos();
        List<CompoundTag> list2;
        if (!blockEntitiesPos.isEmpty()) {
            list2 = new ArrayList<CompoundTag>(blockEntitiesPos.size());
            for (final BlockPos blockPos : blockEntitiesPos) {
                final CompoundTag blockEntityNbtForSaving = chunk.getBlockEntityNbtForSaving(blockPos, level.registryAccess());
                if (blockEntityNbtForSaving != null) {
                    list2.add(blockEntityNbtForSaving);
                }
            }
        }
        else {
            list2 = Collections.emptyList();
        }
        long[] longs = null;
        List<CompoundTag> list3;
        if (chunk.getPersistedStatus().getChunkType() == ChunkType.PROTOCHUNK) {
            final ProtoChunk protoChunk = (ProtoChunk)chunk;
            final int entitySize = protoChunk.getEntities().size();
            if (entitySize > 0) {
                list3 = new ArrayList<CompoundTag>(Math.max(16, entitySize));
                list3.addAll(protoChunk.getEntities());
            }
            else {
                list3 = Collections.emptyList();
            }
            final CarvingMask carvingMask = protoChunk.getCarvingMask();
            if (carvingMask != null) {
                longs = carvingMask.toArray();
            }
        }
        else {
            list3 = Collections.emptyList();
        }
        final Map<Heightmap.Types, long[]> map = new EnumMap<Heightmap.Types, long[]>(Heightmap.Types.class);
        for (final Map.Entry<Heightmap.Types, Heightmap> entry : chunk.getHeightmaps()) {
            if (chunk.getPersistedStatus().heightmapsAfter().contains(entry.getKey())) {
                final long[] rawData = entry.getValue().getRawData();
                map.put(entry.getKey(), rawData.clone());
            }
        }
        final ChunkAccess.PackedTicks ticksForSerialization = chunk.getTicksForSerialization(level.getGameTime());
        final ShortList[] postProcessing = chunk.getPostProcessing();
        final ShortList[] lists = new ShortList[postProcessing.length];
        for (int i = 0, len = postProcessing.length; i < len; ++i) {
            final ShortList source = postProcessing[i];
            if (source != null && !source.isEmpty()) {
                lists[i] = (ShortList)new ShortArrayList(source);
            }
        }
        final CompoundTag compoundTag = packStructureData(StructurePieceSerializationContext.fromLevel(level), pos, chunk.getAllStarts(), chunk.getAllReferences());
        CompoundTag persistentDataContainer = null;
        if (!chunk.persistentDataContainer.isEmpty()) {
            persistentDataContainer = chunk.persistentDataContainer.toTagCompound();
        }
        return new SerializableChunkData(level.palettedContainerFactory(), pos, chunk.getMinSectionY(), level.getGameTime(), chunk.getInhabitedTime(), chunk.getPersistedStatus(), Optionull.map(chunk.getBlendingData(), BlendingData::pack), chunk.getBelowZeroRetrogen(), chunk.getUpgradeData().copy(), longs, map, ticksForSerialization, lists, chunk.isLightCorrect(), list, list3, list2, compoundTag, persistentDataContainer);
    }
    
    public CompoundTag write() {
        final CompoundTag compoundTag = NbtUtils.addCurrentDataVersion(new CompoundTag());
        compoundTag.putInt("xPos", this.chunkPos.x);
        compoundTag.putInt("yPos", this.minSectionY);
        compoundTag.putInt("zPos", this.chunkPos.z);
        compoundTag.putLong("LastUpdate", this.lastUpdateTime);
        compoundTag.putLong("InhabitedTime", this.inhabitedTime);
        compoundTag.putString("Status", BuiltInRegistries.CHUNK_STATUS.getKey(this.chunkStatus).toString());
        compoundTag.storeNullable("blending_data", BlendingData.Packed.CODEC, this.blendingData);
        compoundTag.storeNullable("below_zero_retrogen", BelowZeroRetrogen.CODEC, this.belowZeroRetrogen);
        if (!this.upgradeData.isEmpty()) {
            compoundTag.put("UpgradeData", this.upgradeData.write());
        }
        final ListTag listTag = new ListTag();
        final Codec<PalettedContainer<BlockState>> codec = this.containerFactory.blockStatesContainerCodec();
        final Codec<PalettedContainerRO<Holder<Biome>>> codec2 = this.containerFactory.biomeContainerCodec();
        CompoundTag compoundTag2 = null;
        for (final SectionData sectionData : this.sectionData) {
            final CompoundTag sectionNBT;
            compoundTag2 = (sectionNBT = new CompoundTag());
            final LevelChunkSection levelChunkSection = sectionData.chunkSection;
            if (levelChunkSection != null) {
                compoundTag2.store("block_states", codec, levelChunkSection.getStates());
                compoundTag2.store("biomes", codec2, levelChunkSection.getBiomes());
            }
            if (sectionData.blockLight != null) {
                compoundTag2.putByteArray("BlockLight", sectionData.blockLight.getData());
            }
            if (sectionData.skyLight != null) {
                compoundTag2.putByteArray("SkyLight", sectionData.skyLight.getData());
            }
            final int blockState = sectionData.starlight$getBlockLightState();
            final int skyState = sectionData.starlight$getSkyLightState();
            if (blockState > 0) {
                sectionNBT.putInt("starlight.blocklight_state", blockState);
            }
            if (skyState > 0) {
                sectionNBT.putInt("starlight.skylight_state", skyState);
            }
            if (!compoundTag2.isEmpty()) {
                compoundTag2.putByte("Y", (byte)sectionData.y);
                ((AbstractList<CompoundTag>)listTag).add(compoundTag2);
            }
        }
        compoundTag.put("sections", listTag);
        if (this.lightCorrect) {
            compoundTag.putBoolean("isLightOn", true);
        }
        final ListTag listTag2 = new ListTag();
        listTag2.addAll(this.blockEntities);
        compoundTag.put("block_entities", listTag2);
        if (this.chunkStatus.getChunkType() == ChunkType.PROTOCHUNK) {
            final ListTag listTag3 = new ListTag();
            listTag3.addAll(this.entities);
            compoundTag.put("entities", listTag3);
            if (this.carvingMask != null) {
                compoundTag.putLongArray("carving_mask", this.carvingMask);
            }
        }
        saveTicks(compoundTag, this.packedTicks);
        compoundTag.put("PostProcessing", packOffsets(this.postProcessingSections));
        final CompoundTag compoundTag3 = new CompoundTag();
        this.heightmaps.forEach((types, longs) -> compoundTag2.put(types.getSerializationKey(), new LongArrayTag(longs)));
        compoundTag.put("Heightmaps", compoundTag3);
        compoundTag.put("structures", this.structureData);
        if (this.persistentDataContainer != null) {
            compoundTag.put("ChunkBukkitValues", this.persistentDataContainer);
        }
        if (this.lightCorrect && !this.chunkStatus.isBefore(ChunkStatus.LIGHT)) {
            compoundTag.putBoolean("isLightOn", false);
            compoundTag.putInt("starlight.light_version", 10);
        }
        return compoundTag;
    }
    
    private static void saveTicks(final CompoundTag tag, final ChunkAccess.PackedTicks ticks) {
        tag.store("block_ticks", SerializableChunkData.BLOCK_TICKS_CODEC, ticks.blocks());
        tag.store("fluid_ticks", SerializableChunkData.FLUID_TICKS_CODEC, ticks.fluids());
    }
    
    public static ChunkStatus getChunkStatusFromTag(final CompoundTag tag) {
        return (tag != null) ? tag.read("Status", ChunkStatus.CODEC).orElse(ChunkStatus.EMPTY) : ChunkStatus.EMPTY;
    }
    
    private static LevelChunk.PostLoadProcessor postLoadChunk(final ServerLevel level, final List<CompoundTag> entities, final List<CompoundTag> blockEntities) {
        return (entities.isEmpty() && blockEntities.isEmpty()) ? null : (chunk -> {
            if (!entities.isEmpty()) {
                try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(chunk.problemPath(), SerializableChunkData.LOGGER)) {
                    level.addLegacyChunkEntities(EntityType.loadEntitiesRecursive(TagValueInput.create(scopedCollector, level.registryAccess(), entities), level, EntitySpawnReason.LOAD));
                }
            }
            blockEntities.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final CompoundTag compoundTag = iterator.next();
                final boolean booleanOr = compoundTag.getBooleanOr("keepPacked", false);
                if (booleanOr) {
                    chunk.setBlockEntityNbt(compoundTag);
                }
                else {
                    final BlockPos posFromTag = BlockEntity.getPosFromTag(chunk.getPos(), compoundTag);
                    final BlockEntity blockEntity = BlockEntity.loadStatic(posFromTag, chunk.getBlockState(posFromTag), compoundTag, level.registryAccess());
                    if (blockEntity != null) {
                        chunk.setBlockEntity(blockEntity);
                    }
                    else {
                        continue;
                    }
                }
            }
        });
    }
    
    private static CompoundTag packStructureData(final StructurePieceSerializationContext context, final ChunkPos pos, final Map<Structure, StructureStart> structureStarts, final Map<Structure, LongSet> references) {
        final CompoundTag compoundTag = new CompoundTag();
        final CompoundTag compoundTag2 = new CompoundTag();
        final Registry<Structure> registry = context.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Structure>>)Registries.STRUCTURE);
        for (final Map.Entry<Structure, StructureStart> entry : structureStarts.entrySet()) {
            final Identifier key = registry.getKey(entry.getKey());
            compoundTag2.put(key.toString(), entry.getValue().createTag(context, pos));
        }
        compoundTag.put("starts", compoundTag2);
        final CompoundTag compoundTag3 = new CompoundTag();
        for (final Map.Entry<Structure, LongSet> entry2 : references.entrySet()) {
            if (!entry2.getValue().isEmpty()) {
                final Identifier key2 = registry.getKey(entry2.getKey());
                compoundTag3.putLongArray(key2.toString(), entry2.getValue().toLongArray());
            }
        }
        compoundTag.put("References", compoundTag3);
        return compoundTag;
    }
    
    private static Map<Structure, StructureStart> unpackStructureStart(final StructurePieceSerializationContext context, final CompoundTag tag, final long seed) {
        final Map<Structure, StructureStart> map = (Map<Structure, StructureStart>)Maps.newHashMap();
        final Registry<Structure> registry = context.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Structure>>)Registries.STRUCTURE);
        final CompoundTag compoundOrEmpty = tag.getCompoundOrEmpty("starts");
        for (final String string : compoundOrEmpty.keySet()) {
            final Identifier identifier = Identifier.tryParse(string);
            final Structure structure = registry.getValue(identifier);
            if (structure == null) {
                SerializableChunkData.LOGGER.error("Unknown structure start: {}", identifier);
            }
            else {
                final StructureStart structureStart = StructureStart.loadStaticStart(context, compoundOrEmpty.getCompoundOrEmpty(string), seed);
                if (structureStart == null) {
                    continue;
                }
                final Tag persistentBase = compoundOrEmpty.getCompoundOrEmpty(string).get("StructureBukkitValues");
                if (persistentBase instanceof final CompoundTag compoundTag) {
                    structureStart.persistentDataContainer.putAll(compoundTag);
                }
                map.put(structure, structureStart);
            }
        }
        return map;
    }
    
    private static Map<Structure, LongSet> unpackStructureReferences(final RegistryAccess registries, final ChunkPos pos, final CompoundTag tag) {
        final Map<Structure, LongSet> map = (Map<Structure, LongSet>)Maps.newHashMap();
        final Registry<Structure> registry = registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Structure>>)Registries.STRUCTURE);
        final CompoundTag compoundOrEmpty = tag.getCompoundOrEmpty("References");
        compoundOrEmpty.forEach((string, tag1) -> {
            final Identifier identifier = Identifier.tryParse(string);
            final Structure structure = registry.getValue(identifier);
            if (structure == null) {
                SerializableChunkData.LOGGER.warn("Found reference to unknown structure '{}' in chunk {}, discarding", identifier, pos);
            }
            else {
                final Optional<long[]> longArray = tag1.asLongArray();
                if (!longArray.isEmpty()) {
                    map.put(structure, new LongOpenHashSet(Arrays.stream(longArray.get()).filter(l -> {
                        final ChunkPos chunkPos = new ChunkPos(l);
                        if (chunkPos.getChessboardDistance(pos) > 8) {
                            SerializableChunkData.LOGGER.warn("Found invalid structure reference [ {} @ {} ] for chunk {}.", identifier, chunkPos, pos);
                            return false;
                        }
                        else {
                            return true;
                        }
                    }).toArray()));
                }
            }
            return;
        });
        return map;
    }
    
    private static ListTag packOffsets(final ShortList[] offsets) {
        final ListTag listTag = new ListTag();
        for (final ShortList list : offsets) {
            final ListTag listTag2 = new ListTag();
            if (list != null) {
                for (int i = 0; i < list.size(); ++i) {
                    ((AbstractList<ShortTag>)listTag2).add(ShortTag.valueOf(list.getShort(i)));
                }
            }
            ((AbstractList<ListTag>)listTag).add(listTag2);
        }
        return listTag;
    }
    
    static {
        BLOCK_TICKS_CODEC = SavedTick.codec(BuiltInRegistries.BLOCK.byNameCodec()).listOf();
        FLUID_TICKS_CODEC = SavedTick.codec(BuiltInRegistries.FLUID.byNameCodec()).listOf();
        LOGGER = LogUtils.getLogger();
        CURRENT_DATA_VERSION = SharedConstants.getCurrentVersion().dataVersion().version();
        JUST_CORRUPT_IT = Boolean.getBoolean("Paper.ignoreWorldDataVersion");
    }
    
    public static class ChunkReadException extends NbtException
    {
        public ChunkReadException(final String message) {
            super(message);
        }
    }
    
    public static final class SectionData implements StarlightSectionData
    {
        private final int y;
        @Nullable
        private final LevelChunkSection chunkSection;
        @Nullable
        private final DataLayer blockLight;
        @Nullable
        private final DataLayer skyLight;
        private int blockLightState;
        private int skyLightState;
        
        @Override
        public final int starlight$getBlockLightState() {
            return this.blockLightState;
        }
        
        @Override
        public final void starlight$setBlockLightState(final int state) {
            this.blockLightState = state;
        }
        
        @Override
        public final int starlight$getSkyLightState() {
            return this.skyLightState;
        }
        
        @Override
        public final void starlight$setSkyLightState(final int state) {
            this.skyLightState = state;
        }
        
        public SectionData(final int y, @Nullable final LevelChunkSection chunkSection, @Nullable final DataLayer blockLight, @Nullable final DataLayer skyLight) {
            this.blockLightState = -1;
            this.skyLightState = -1;
            this.y = y;
            this.chunkSection = chunkSection;
            this.blockLight = blockLight;
            this.skyLight = skyLight;
        }
        
        public int y() {
            return this.y;
        }
        
        @Nullable
        public LevelChunkSection chunkSection() {
            return this.chunkSection;
        }
        
        @Nullable
        public DataLayer blockLight() {
            return this.blockLight;
        }
        
        @Nullable
        public DataLayer skyLight() {
            return this.skyLight;
        }
    }
}
