/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk.storage;

import ca.spottedleaf.moonrise.common.util.MixinWorkarounds;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray;
import ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine;
import ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.Optionull;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ProtoChunkTicks;
import net.minecraft.world.ticks.SavedTick;
import org.slf4j.Logger;

public record SerializableChunkData(PalettedContainerFactory containerFactory, ChunkPos chunkPos, int minSectionY, long lastUpdateTime, long inhabitedTime, ChunkStatus chunkStatus, @org.jspecify.annotations.Nullable BlendingData.Packed blendingData, @org.jspecify.annotations.Nullable BelowZeroRetrogen belowZeroRetrogen, UpgradeData upgradeData, long @org.jspecify.annotations.Nullable [] carvingMask, Map<Heightmap.Types, long[]> heightmaps, ChunkAccess.PackedTicks packedTicks, @org.jspecify.annotations.Nullable ShortList[] postProcessingSections, boolean lightCorrect, List<SectionData> sectionData, List<CompoundTag> entities, List<CompoundTag> blockEntities, CompoundTag structureData, @org.jspecify.annotations.Nullable Tag persistentDataContainer) {
    private static final Codec<List<SavedTick<Block>>> BLOCK_TICKS_CODEC = SavedTick.codec(BuiltInRegistries.BLOCK.byNameCodec()).listOf();
    private static final Codec<List<SavedTick<Fluid>>> FLUID_TICKS_CODEC = SavedTick.codec(BuiltInRegistries.FLUID.byNameCodec()).listOf();
    private static final Logger LOGGER = LogUtils.getLogger();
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
    private static final int CURRENT_DATA_VERSION = SharedConstants.getCurrentVersion().dataVersion().version();
    private static final boolean JUST_CORRUPT_IT = Boolean.getBoolean("Paper.ignoreWorldDataVersion");
    private static transient /* synthetic */ String atbBFXTlwn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static ChunkPos getChunkCoordinate(CompoundTag chunkData) {
        int dataVersion = NbtUtils.getDataVersion(chunkData);
        if (dataVersion < 2842) {
            CompoundTag levelData = chunkData.getCompoundOrEmpty("Level");
            return new ChunkPos(levelData.getIntOr(X_POS_TAG, 0), levelData.getIntOr(Z_POS_TAG, 0));
        }
        return new ChunkPos(chunkData.getIntOr(X_POS_TAG, 0), chunkData.getIntOr(Z_POS_TAG, 0));
    }

    public static long getLastWorldSaveTime(CompoundTag chunkData) {
        int dataVersion = NbtUtils.getDataVersion(chunkData);
        if (dataVersion < 2842) {
            CompoundTag levelData = chunkData.getCompoundOrEmpty("Level");
            return levelData.getLongOr("LastUpdate", 0L);
        }
        return chunkData.getLongOr("LastUpdate", 0L);
    }

    public static SerializableChunkData parse(LevelHeightAccessor level, PalettedContainerFactory containerFactory, CompoundTag tag) {
        ServerLevel serverLevel = (ServerLevel)level;
        if (tag.getString("Status").isEmpty()) {
            return null;
        }
        tag.getInt("DataVersion").ifPresent(dataVersion -> {
            if (!JUST_CORRUPT_IT && dataVersion > CURRENT_DATA_VERSION) {
                new RuntimeException("Server attempted to load chunk saved with newer version of minecraft! " + dataVersion + " > " + CURRENT_DATA_VERSION).printStackTrace();
                System.exit(1);
            }
        });
        ChunkPos chunkPos = new ChunkPos(tag.getIntOr(X_POS_TAG, 0), tag.getIntOr(Z_POS_TAG, 0));
        long longOr = tag.getLongOr("LastUpdate", 0L);
        long longOr1 = tag.getLongOr("InhabitedTime", 0L);
        ChunkStatus chunkStatus = tag.read("Status", ChunkStatus.CODEC).orElse(ChunkStatus.EMPTY);
        UpgradeData upgradeData = tag.getCompound(TAG_UPGRADE_DATA).map(compoundTag1 -> new UpgradeData((CompoundTag)compoundTag1, level)).orElse(UpgradeData.EMPTY);
        boolean booleanOr = chunkStatus.isOrAfter(ChunkStatus.LIGHT) && tag.get(IS_LIGHT_ON_TAG) != null && tag.getIntOr("starlight.light_version", -1) == 10;
        BlendingData.Packed packed = tag.read("blending_data", BlendingData.Packed.CODEC).orElse(null);
        BelowZeroRetrogen belowZeroRetrogen = tag.read("below_zero_retrogen", BelowZeroRetrogen.CODEC).orElse(null);
        long[] longs = tag.getLongArray("carving_mask").orElse(null);
        EnumMap<Heightmap.Types, long[]> map = new EnumMap<Heightmap.Types, long[]>(Heightmap.Types.class);
        tag.getCompound(HEIGHTMAPS_TAG).ifPresent(compoundTag1 -> {
            for (Heightmap.Types types : chunkStatus.heightmapsAfter()) {
                compoundTag1.getLongArray(types.getSerializationKey()).ifPresent(longs1 -> map.put(types, (long[])longs1));
            }
        });
        List<SavedTick<Block>> list = SavedTick.filterTickListForChunk(tag.read(BLOCK_TICKS_TAG, BLOCK_TICKS_CODEC).orElse(List.of()), chunkPos);
        List<SavedTick<Fluid>> list1 = SavedTick.filterTickListForChunk(tag.read(FLUID_TICKS_TAG, FLUID_TICKS_CODEC).orElse(List.of()), chunkPos);
        ChunkAccess.PackedTicks packedTicks = new ChunkAccess.PackedTicks(list, list1);
        ListTag listOrEmpty = tag.getListOrEmpty("PostProcessing");
        ShortList[] lists = new ShortList[listOrEmpty.size()];
        for (int i = 0; i < listOrEmpty.size(); ++i) {
            ListTag listTag = listOrEmpty.getList(i).orElse(null);
            if (listTag == null || listTag.isEmpty()) continue;
            ShortArrayList list2 = new ShortArrayList(listTag.size());
            for (int i1 = 0; i1 < listTag.size(); ++i1) {
                list2.add(listTag.getShortOr(i1, (short)0));
            }
            lists[i] = list2;
        }
        List<CompoundTag> list3 = tag.getList("entities").stream().flatMap(ListTag::compoundStream).toList();
        List<CompoundTag> list4 = tag.getList("block_entities").stream().flatMap(ListTag::compoundStream).toList();
        CompoundTag compoundOrEmpty = tag.getCompoundOrEmpty("structures");
        ListTag listOrEmpty1 = tag.getListOrEmpty(SECTIONS_TAG);
        ArrayList<SectionData> list5 = new ArrayList<SectionData>(listOrEmpty1.size());
        Codec<PalettedContainer<Holder<Biome>>> codec = containerFactory.biomeContainerRWCodec();
        Codec<PalettedContainer<BlockState>> codec1 = containerFactory.blockStatesContainerCodec();
        for (int i2 = 0; i2 < listOrEmpty1.size(); ++i2) {
            LevelChunkSection levelChunkSection;
            CompoundTag compoundTag;
            Optional<CompoundTag> compound = listOrEmpty1.getCompound(i2);
            if (compound.isEmpty()) continue;
            CompoundTag sectionData = compoundTag = compound.get();
            byte byteOr = compoundTag.getByteOr("Y", (byte)0);
            if (byteOr >= level.getMinSectionY() && byteOr <= level.getMaxSectionY()) {
                BlockState[] presetBlockStates = serverLevel.chunkPacketBlockController.getPresetBlockStates(serverLevel, chunkPos, byteOr);
                Codec<PalettedContainer<BlockState>> blockStateCodec = presetBlockStates == null ? codec1 : PalettedContainer.codecRW(BlockState.CODEC, containerFactory.blockStatesStrategy(), Blocks.AIR.defaultBlockState(), presetBlockStates);
                PalettedContainer palettedContainer = compoundTag.getCompound("block_states").map(compoundTag1 -> (PalettedContainer)blockStateCodec.parse(NbtOps.INSTANCE, compoundTag1).promotePartial(string -> SerializableChunkData.logErrors(chunkPos, byteOr, string)).getOrThrow(ChunkReadException::new)).orElseGet(containerFactory::createForBlockStates);
                PalettedContainer palettedContainerRo = compoundTag.getCompound("biomes").map(compoundTag1 -> (PalettedContainer)codec.parse(NbtOps.INSTANCE, compoundTag1).promotePartial(string -> SerializableChunkData.logErrors(chunkPos, byteOr, string)).getOrThrow(ChunkReadException::new)).orElseGet(containerFactory::createForBiomes);
                levelChunkSection = new LevelChunkSection(palettedContainer, palettedContainerRo);
            } else {
                levelChunkSection = null;
            }
            DataLayer dataLayer = compoundTag.getByteArray(BLOCK_LIGHT_TAG).map(DataLayer::new).orElse(null);
            DataLayer dataLayer1 = compoundTag.getByteArray(SKY_LIGHT_TAG).map(DataLayer::new).orElse(null);
            SectionData serializableChunkData = new SectionData(byteOr, levelChunkSection, dataLayer, dataLayer1);
            if (sectionData.contains("starlight.blocklight_state")) {
                ((StarlightSectionData)serializableChunkData).starlight$setBlockLightState(sectionData.getIntOr("starlight.blocklight_state", 0));
            }
            if (sectionData.contains("starlight.skylight_state")) {
                ((StarlightSectionData)serializableChunkData).starlight$setSkyLightState(sectionData.getIntOr("starlight.skylight_state", 0));
            }
            list5.add(serializableChunkData);
        }
        return new SerializableChunkData(containerFactory, chunkPos, level.getMinSectionY(), longOr, longOr1, chunkStatus, packed, belowZeroRetrogen, upgradeData, longs, map, packedTicks, lists, booleanOr, list5, list3, list4, compoundOrEmpty, tag.get("ChunkBukkitValues"));
    }

    private ProtoChunk loadStarlightLightData(ServerLevel world, ProtoChunk ret) {
        boolean hasSkyLight = world.dimensionType().hasSkyLight();
        int minSection = WorldUtil.getMinLightSection(world);
        SWMRNibbleArray[] blockNibbles = StarLightEngine.getFilledEmptyLight(world);
        SWMRNibbleArray[] skyNibbles = StarLightEngine.getFilledEmptyLight(world);
        if (!this.lightCorrect) {
            ret.starlight$setBlockNibbles(blockNibbles);
            ret.starlight$setSkyNibbles(skyNibbles);
            return ret;
        }
        try {
            for (SectionData sectionData : this.sectionData) {
                int y = sectionData.y();
                DataLayer blockLight = sectionData.blockLight();
                DataLayer skyLight = sectionData.skyLight();
                int blockState = ((StarlightSectionData)sectionData).starlight$getBlockLightState();
                int skyState = ((StarlightSectionData)sectionData).starlight$getSkyLightState();
                if (blockState >= 0) {
                    blockNibbles[y - minSection] = blockLight != null ? new SWMRNibbleArray(MixinWorkarounds.clone(blockLight.getData()), blockState) : new SWMRNibbleArray(null, blockState);
                }
                if (skyState < 0 || !hasSkyLight) continue;
                if (skyLight != null) {
                    skyNibbles[y - minSection] = new SWMRNibbleArray(MixinWorkarounds.clone(skyLight.getData()), skyState);
                    continue;
                }
                skyNibbles[y - minSection] = new SWMRNibbleArray(null, skyState);
            }
            ret.starlight$setBlockNibbles(blockNibbles);
            ret.starlight$setSkyNibbles(skyNibbles);
        }
        catch (Throwable thr) {
            ret.setLightCorrect(false);
            LOGGER.error("Failed to parse light data for chunk " + String.valueOf(ret.getPos()) + " in world '" + WorldUtil.getWorldName(world) + "'", thr);
        }
        return ret;
    }

    public ProtoChunk read(ServerLevel level, PoiManager poiManager, RegionStorageInfo regionStorageInfo, ChunkPos pos) {
        Iterator protoChunkTicks1;
        ChunkAccess chunkAccess;
        if (!Objects.equals(pos, this.chunkPos)) {
            LOGGER.error("Chunk file at {} is in the wrong location; relocating. (Expected {}, got {})", pos, pos, this.chunkPos);
            level.getServer().reportMisplacedChunk(this.chunkPos, pos, regionStorageInfo);
        }
        int sectionsCount = level.getSectionsCount();
        LevelChunkSection[] levelChunkSections = new LevelChunkSection[sectionsCount];
        boolean hasSkyLight = level.dimensionType().hasSkyLight();
        ServerChunkCache chunkSource = level.getChunkSource();
        LevelLightEngine lightEngine = ((ChunkSource)chunkSource).getLightEngine();
        PalettedContainerFactory palettedContainerFactory = level.palettedContainerFactory();
        boolean flag = false;
        for (SectionData sectionData : this.sectionData) {
            boolean flag2;
            SectionPos sectionPos = SectionPos.of(pos, sectionData.y);
            if (sectionData.chunkSection != null) {
                levelChunkSections[level.getSectionIndexFromSectionY((int)sectionData.y)] = sectionData.chunkSection;
            }
            boolean flag1 = sectionData.blockLight != null;
            boolean bl = flag2 = hasSkyLight && sectionData.skyLight != null;
            if (!flag1 && !flag2) continue;
            if (!flag) {
                lightEngine.retainData(pos, true);
                flag = true;
            }
            if (flag1) {
                lightEngine.queueSectionData(LightLayer.BLOCK, sectionPos, sectionData.blockLight);
            }
            if (!flag2) continue;
            lightEngine.queueSectionData(LightLayer.SKY, sectionPos, sectionData.skyLight);
        }
        ChunkType chunkType = this.chunkStatus.getChunkType();
        if (chunkType == ChunkType.LEVELCHUNK) {
            LevelChunkTicks<Block> levelChunkTicks = new LevelChunkTicks<Block>(this.packedTicks.blocks());
            LevelChunkTicks<Fluid> levelChunkTicks1 = new LevelChunkTicks<Fluid>(this.packedTicks.fluids());
            chunkAccess = new LevelChunk(level.getLevel(), pos, this.upgradeData, levelChunkTicks, levelChunkTicks1, this.inhabitedTime, levelChunkSections, SerializableChunkData.postLoadChunk(level, this.entities, this.blockEntities), BlendingData.unpack(this.blendingData));
        } else {
            ProtoChunkTicks<Block> protoChunkTicks = ProtoChunkTicks.load(this.packedTicks.blocks());
            protoChunkTicks1 = ProtoChunkTicks.load(this.packedTicks.fluids());
            ProtoChunk protoChunk = new ProtoChunk(pos, this.upgradeData, levelChunkSections, protoChunkTicks, (ProtoChunkTicks<Fluid>)((Object)protoChunkTicks1), level, palettedContainerFactory, BlendingData.unpack(this.blendingData));
            chunkAccess = protoChunk;
            protoChunk.setInhabitedTime(this.inhabitedTime);
            if (this.belowZeroRetrogen != null) {
                protoChunk.setBelowZeroRetrogen(this.belowZeroRetrogen);
            }
            protoChunk.setPersistedStatus(this.chunkStatus);
            if (this.chunkStatus.isOrAfter(ChunkStatus.INITIALIZE_LIGHT)) {
                protoChunk.setLightEngine(lightEngine);
            }
        }
        protoChunkTicks1 = this.persistentDataContainer;
        if (protoChunkTicks1 instanceof CompoundTag) {
            CompoundTag compoundTag = (CompoundTag)((Object)protoChunkTicks1);
            chunkAccess.persistentDataContainer.putAll(compoundTag);
        }
        chunkAccess.setLightCorrect(this.lightCorrect);
        EnumSet<Heightmap.Types> set = EnumSet.noneOf(Heightmap.Types.class);
        for (Heightmap.Types types : chunkAccess.getPersistedStatus().heightmapsAfter()) {
            long[] longs = this.heightmaps.get(types);
            if (longs != null) {
                chunkAccess.setHeightmap(types, longs);
                continue;
            }
            set.add(types);
        }
        Heightmap.primeHeightmaps(chunkAccess, set);
        chunkAccess.setAllStarts(SerializableChunkData.unpackStructureStart(StructurePieceSerializationContext.fromLevel(level), this.structureData, level.getSeed()));
        chunkAccess.setAllReferences(SerializableChunkData.unpackStructureReferences(level.registryAccess(), pos, this.structureData));
        for (int i = 0; i < this.postProcessingSections.length; ++i) {
            ShortList list = this.postProcessingSections[i];
            if (list == null) continue;
            chunkAccess.addPackedPostProcess(list, i);
        }
        if (chunkType == ChunkType.LEVELCHUNK) {
            return this.loadStarlightLightData(level, new ImposterProtoChunk((LevelChunk)chunkAccess, false));
        }
        ProtoChunk protoChunk1 = (ProtoChunk)chunkAccess;
        for (CompoundTag compoundTag : this.entities) {
            protoChunk1.addEntity(compoundTag);
        }
        for (CompoundTag compoundTag : this.blockEntities) {
            protoChunk1.setBlockEntityNbt(compoundTag);
        }
        if (this.carvingMask != null) {
            protoChunk1.setCarvingMask(new CarvingMask(this.carvingMask, chunkAccess.getMinY()));
        }
        return this.loadStarlightLightData(level, protoChunk1);
    }

    private static void logErrors(ChunkPos chunkPos, int sectionY, String error) {
        LOGGER.error("Recoverable errors when loading section [{}, {}, {}]: {}", chunkPos.x, sectionY, chunkPos.z, error);
    }

    public static SerializableChunkData copyOf(ServerLevel level, ChunkAccess chunk) {
        List<CompoundTag> list2;
        List<CompoundTag> list1;
        if (!chunk.canBeSerialized()) {
            throw new IllegalArgumentException("Chunk can't be serialized: " + String.valueOf(chunk));
        }
        ChunkPos pos = chunk.getPos();
        int minLightSection = WorldUtil.getMinLightSection(level);
        int maxLightSection = WorldUtil.getMaxLightSection(level);
        int minBlockSection = WorldUtil.getMinSection(level);
        int expectedSectionCount = maxLightSection - minLightSection + 1;
        ArrayList<SectionData> list = new ArrayList<SectionData>(expectedSectionCount);
        LevelChunkSection[] chunkSections = chunk.getSections();
        SWMRNibbleArray[] blockNibbles = chunk.starlight$getBlockNibbles();
        SWMRNibbleArray[] skyNibbles = chunk.starlight$getSkyNibbles();
        for (int lightSection = minLightSection; lightSection <= maxLightSection; ++lightSection) {
            int lightSectionIdx = lightSection - minLightSection;
            int blockSectionIdx = lightSection - minBlockSection;
            LevelChunkSection chunkSection = blockSectionIdx >= 0 && blockSectionIdx < chunkSections.length ? chunkSections[blockSectionIdx].copy() : null;
            SWMRNibbleArray.SaveState blockNibble = blockNibbles[lightSectionIdx].getSaveState();
            SWMRNibbleArray.SaveState skyNibble = skyNibbles[lightSectionIdx].getSaveState();
            if (chunkSection == null && blockNibble == null && skyNibble == null) continue;
            SectionData sectionData = new SectionData(lightSection, chunkSection, blockNibble == null ? null : (blockNibble.data == null ? null : new DataLayer(blockNibble.data)), skyNibble == null ? null : (skyNibble.data == null ? null : new DataLayer(skyNibble.data)));
            if (blockNibble != null) {
                ((StarlightSectionData)sectionData).starlight$setBlockLightState(blockNibble.state);
            }
            if (skyNibble != null) {
                ((StarlightSectionData)sectionData).starlight$setSkyLightState(skyNibble.state);
            }
            list.add(sectionData);
        }
        Set<BlockPos> blockEntitiesPos = chunk.getBlockEntitiesPos();
        if (!blockEntitiesPos.isEmpty()) {
            list1 = new ArrayList(blockEntitiesPos.size());
            for (BlockPos blockPos : blockEntitiesPos) {
                CompoundTag blockEntityNbtForSaving = chunk.getBlockEntityNbtForSaving(blockPos, level.registryAccess());
                if (blockEntityNbtForSaving == null) continue;
                list1.add(blockEntityNbtForSaving);
            }
        } else {
            list1 = Collections.emptyList();
        }
        long[] longs = null;
        if (chunk.getPersistedStatus().getChunkType() == ChunkType.PROTOCHUNK) {
            ProtoChunk protoChunk = (ProtoChunk)chunk;
            int entitySize = protoChunk.getEntities().size();
            if (entitySize > 0) {
                list2 = new ArrayList(Math.max(16, entitySize));
                list2.addAll(protoChunk.getEntities());
            } else {
                list2 = Collections.emptyList();
            }
            CarvingMask carvingMask = protoChunk.getCarvingMask();
            if (carvingMask != null) {
                longs = carvingMask.toArray();
            }
        } else {
            list2 = Collections.emptyList();
        }
        EnumMap<Heightmap.Types, long[]> map = new EnumMap<Heightmap.Types, long[]>(Heightmap.Types.class);
        for (Map.Entry<Heightmap.Types, Heightmap> entry : chunk.getHeightmaps()) {
            if (!chunk.getPersistedStatus().heightmapsAfter().contains(entry.getKey())) continue;
            long[] rawData = entry.getValue().getRawData();
            map.put(entry.getKey(), (long[])rawData.clone());
        }
        ChunkAccess.PackedTicks ticksForSerialization = chunk.getTicksForSerialization(level.getGameTime());
        ShortList[] postProcessing = chunk.getPostProcessing();
        ShortList[] lists = new ShortList[postProcessing.length];
        for (ShortList source : postProcessing) {
            if (source == null || source.isEmpty()) continue;
            lists[i] = new ShortArrayList(source);
        }
        CompoundTag compoundTag = SerializableChunkData.packStructureData(StructurePieceSerializationContext.fromLevel(level), pos, chunk.getAllStarts(), chunk.getAllReferences());
        CompoundTag persistentDataContainer = null;
        if (!chunk.persistentDataContainer.isEmpty()) {
            persistentDataContainer = chunk.persistentDataContainer.toTagCompound();
        }
        return new SerializableChunkData(level.palettedContainerFactory(), pos, chunk.getMinSectionY(), level.getGameTime(), chunk.getInhabitedTime(), chunk.getPersistedStatus(), Optionull.map(chunk.getBlendingData(), BlendingData::pack), chunk.getBelowZeroRetrogen(), chunk.getUpgradeData().copy(), longs, map, ticksForSerialization, lists, chunk.isLightCorrect(), list, list2, list1, compoundTag, persistentDataContainer);
    }

    public CompoundTag write() {
        CompoundTag compoundTag = NbtUtils.addCurrentDataVersion(new CompoundTag());
        compoundTag.putInt(X_POS_TAG, this.chunkPos.x);
        compoundTag.putInt("yPos", this.minSectionY);
        compoundTag.putInt(Z_POS_TAG, this.chunkPos.z);
        compoundTag.putLong("LastUpdate", this.lastUpdateTime);
        compoundTag.putLong("InhabitedTime", this.inhabitedTime);
        compoundTag.putString("Status", BuiltInRegistries.CHUNK_STATUS.getKey(this.chunkStatus).toString());
        compoundTag.storeNullable("blending_data", BlendingData.Packed.CODEC, this.blendingData);
        compoundTag.storeNullable("below_zero_retrogen", BelowZeroRetrogen.CODEC, this.belowZeroRetrogen);
        if (!this.upgradeData.isEmpty()) {
            compoundTag.put(TAG_UPGRADE_DATA, this.upgradeData.write());
        }
        ListTag listTag = new ListTag();
        Codec<PalettedContainer<BlockState>> codec = this.containerFactory.blockStatesContainerCodec();
        Codec<PalettedContainerRO<Holder<Biome>>> codec1 = this.containerFactory.biomeContainerCodec();
        for (SectionData sectionData : this.sectionData) {
            CompoundTag compoundTag1;
            CompoundTag sectionNBT = compoundTag1 = new CompoundTag();
            LevelChunkSection levelChunkSection = sectionData.chunkSection;
            if (levelChunkSection != null) {
                compoundTag1.store("block_states", codec, levelChunkSection.getStates());
                compoundTag1.store("biomes", codec1, levelChunkSection.getBiomes());
            }
            if (sectionData.blockLight != null) {
                compoundTag1.putByteArray(BLOCK_LIGHT_TAG, sectionData.blockLight.getData());
            }
            if (sectionData.skyLight != null) {
                compoundTag1.putByteArray(SKY_LIGHT_TAG, sectionData.skyLight.getData());
            }
            int blockState = ((StarlightSectionData)sectionData).starlight$getBlockLightState();
            int skyState = ((StarlightSectionData)sectionData).starlight$getSkyLightState();
            if (blockState > 0) {
                sectionNBT.putInt("starlight.blocklight_state", blockState);
            }
            if (skyState > 0) {
                sectionNBT.putInt("starlight.skylight_state", skyState);
            }
            if (compoundTag1.isEmpty()) continue;
            compoundTag1.putByte("Y", (byte)sectionData.y);
            listTag.add(compoundTag1);
        }
        compoundTag.put(SECTIONS_TAG, listTag);
        if (this.lightCorrect) {
            compoundTag.putBoolean(IS_LIGHT_ON_TAG, true);
        }
        ListTag listTag1 = new ListTag();
        listTag1.addAll(this.blockEntities);
        compoundTag.put("block_entities", listTag1);
        if (this.chunkStatus.getChunkType() == ChunkType.PROTOCHUNK) {
            ListTag listTag2 = new ListTag();
            listTag2.addAll(this.entities);
            compoundTag.put("entities", listTag2);
            if (this.carvingMask != null) {
                compoundTag.putLongArray("carving_mask", this.carvingMask);
            }
        }
        SerializableChunkData.saveTicks(compoundTag, this.packedTicks);
        compoundTag.put("PostProcessing", SerializableChunkData.packOffsets(this.postProcessingSections));
        CompoundTag compoundTag2 = new CompoundTag();
        this.heightmaps.forEach((types, longs) -> compoundTag2.put(types.getSerializationKey(), new LongArrayTag((long[])longs)));
        compoundTag.put(HEIGHTMAPS_TAG, compoundTag2);
        compoundTag.put("structures", this.structureData);
        if (this.persistentDataContainer != null) {
            compoundTag.put("ChunkBukkitValues", this.persistentDataContainer);
        }
        if (this.lightCorrect && !this.chunkStatus.isBefore(ChunkStatus.LIGHT)) {
            compoundTag.putBoolean(IS_LIGHT_ON_TAG, false);
            compoundTag.putInt("starlight.light_version", 10);
        }
        return compoundTag;
    }

    private static void saveTicks(CompoundTag tag, ChunkAccess.PackedTicks ticks) {
        tag.store(BLOCK_TICKS_TAG, BLOCK_TICKS_CODEC, ticks.blocks());
        tag.store(FLUID_TICKS_TAG, FLUID_TICKS_CODEC, ticks.fluids());
    }

    public static ChunkStatus getChunkStatusFromTag(@org.jspecify.annotations.Nullable CompoundTag tag) {
        return tag != null ? tag.read("Status", ChunkStatus.CODEC).orElse(ChunkStatus.EMPTY) : ChunkStatus.EMPTY;
    }

    private static @org.jspecify.annotations.Nullable LevelChunk.PostLoadProcessor postLoadChunk(ServerLevel level, List<CompoundTag> entities, List<CompoundTag> blockEntities) {
        return entities.isEmpty() && blockEntities.isEmpty() ? null : chunk -> {
            if (!entities.isEmpty()) {
                try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(chunk.problemPath(), LOGGER);){
                    level.addLegacyChunkEntities(EntityType.loadEntitiesRecursive(TagValueInput.create((ProblemReporter)scopedCollector, (HolderLookup.Provider)level.registryAccess(), entities), level, EntitySpawnReason.LOAD));
                }
            }
            for (CompoundTag compoundTag : blockEntities) {
                boolean booleanOr = compoundTag.getBooleanOr("keepPacked", false);
                if (booleanOr) {
                    chunk.setBlockEntityNbt(compoundTag);
                    continue;
                }
                BlockPos posFromTag = BlockEntity.getPosFromTag(chunk.getPos(), compoundTag);
                BlockEntity blockEntity = BlockEntity.loadStatic(posFromTag, chunk.getBlockState(posFromTag), compoundTag, level.registryAccess());
                if (blockEntity == null) continue;
                chunk.setBlockEntity(blockEntity);
            }
        };
    }

    private static CompoundTag packStructureData(StructurePieceSerializationContext context, ChunkPos pos, Map<Structure, StructureStart> structureStarts, Map<Structure, LongSet> references) {
        CompoundTag compoundTag = new CompoundTag();
        CompoundTag compoundTag1 = new CompoundTag();
        HolderLookup.RegistryLookup registry = context.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (Map.Entry<Structure, StructureStart> entry : structureStarts.entrySet()) {
            Identifier key = registry.getKey(entry.getKey());
            compoundTag1.put(key.toString(), entry.getValue().createTag(context, pos));
        }
        compoundTag.put("starts", compoundTag1);
        CompoundTag compoundTag2 = new CompoundTag();
        for (Map.Entry<Structure, LongSet> entry1 : references.entrySet()) {
            if (entry1.getValue().isEmpty()) continue;
            Identifier key1 = registry.getKey(entry1.getKey());
            compoundTag2.putLongArray(key1.toString(), entry1.getValue().toLongArray());
        }
        compoundTag.put("References", compoundTag2);
        return compoundTag;
    }

    private static Map<Structure, StructureStart> unpackStructureStart(StructurePieceSerializationContext context, CompoundTag tag, long seed) {
        HashMap<Structure, StructureStart> map = Maps.newHashMap();
        HolderLookup.RegistryLookup registry = context.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        CompoundTag compoundOrEmpty = tag.getCompoundOrEmpty("starts");
        for (String string : compoundOrEmpty.keySet()) {
            Identifier identifier = Identifier.tryParse(string);
            Structure structure = (Structure)registry.getValue(identifier);
            if (structure == null) {
                LOGGER.error("Unknown structure start: {}", (Object)identifier);
                continue;
            }
            StructureStart structureStart = StructureStart.loadStaticStart(context, compoundOrEmpty.getCompoundOrEmpty(string), seed);
            if (structureStart == null) continue;
            Tag persistentBase = compoundOrEmpty.getCompoundOrEmpty(string).get("StructureBukkitValues");
            if (persistentBase instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)persistentBase;
                structureStart.persistentDataContainer.putAll(compoundTag);
            }
            map.put(structure, structureStart);
        }
        return map;
    }

    private static Map<Structure, LongSet> unpackStructureReferences(RegistryAccess registries, ChunkPos pos, CompoundTag tag) {
        HashMap<Structure, LongSet> map = Maps.newHashMap();
        HolderLookup.RegistryLookup registry = registries.lookupOrThrow(Registries.STRUCTURE);
        CompoundTag compoundOrEmpty = tag.getCompoundOrEmpty("References");
        compoundOrEmpty.forEach((arg_0, arg_1) -> SerializableChunkData.lambda$unpackStructureReferences$11((Registry)registry, pos, map, arg_0, arg_1));
        return map;
    }

    private static ListTag packOffsets(@org.jspecify.annotations.Nullable ShortList[] offsets) {
        ListTag listTag = new ListTag();
        for (ShortList list : offsets) {
            ListTag listTag1 = new ListTag();
            if (list != null) {
                for (int i = 0; i < list.size(); ++i) {
                    listTag1.add(ShortTag.valueOf(list.getShort(i)));
                }
            }
            listTag.add(listTag1);
        }
        return listTag;
    }

    private static /* synthetic */ void lambda$unpackStructureReferences$11(Registry registry, ChunkPos pos, Map map, String string, Tag tag1) {
        Identifier identifier = Identifier.tryParse(string);
        Structure structure = (Structure)registry.getValue(identifier);
        if (structure == null) {
            LOGGER.warn("Found reference to unknown structure '{}' in chunk {}, discarding", (Object)identifier, (Object)pos);
        } else {
            Optional<long[]> longArray = tag1.asLongArray();
            if (!longArray.isEmpty()) {
                map.put(structure, new LongOpenHashSet(Arrays.stream(longArray.get()).filter(l -> {
                    ChunkPos chunkPos = new ChunkPos(l);
                    if (chunkPos.getChessboardDistance(pos) > 8) {
                        LOGGER.warn("Found invalid structure reference [ {} @ {} ] for chunk {}.", identifier, chunkPos, pos);
                        return false;
                    }
                    return true;
                }).toArray()));
            }
        }
    }

    public static final class SectionData
    implements StarlightSectionData {
        private final int y;
        @Nullable
        private final LevelChunkSection chunkSection;
        @Nullable
        private final DataLayer blockLight;
        @Nullable
        private final DataLayer skyLight;
        private int blockLightState = -1;
        private int skyLightState = -1;
        private static transient /* synthetic */ String xTymoMptLE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public final int starlight$getBlockLightState() {
            return this.blockLightState;
        }

        @Override
        public final void starlight$setBlockLightState(int state) {
            this.blockLightState = state;
        }

        @Override
        public final int starlight$getSkyLightState() {
            return this.skyLightState;
        }

        @Override
        public final void starlight$setSkyLightState(int state) {
            this.skyLightState = state;
        }

        public SectionData(int y, @Nullable LevelChunkSection chunkSection, @Nullable DataLayer blockLight, @Nullable DataLayer skyLight) {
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

    public static class ChunkReadException
    extends NbtException {
        private static transient /* synthetic */ String ouREnyFcXk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public ChunkReadException(String message) {
            super(message);
        }
    }
}

