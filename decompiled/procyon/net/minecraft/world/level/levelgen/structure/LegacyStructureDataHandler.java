// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import net.minecraft.util.Util;
import java.util.HashMap;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import java.util.Optional;
import net.minecraft.nbt.ListTag;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.function.Function;
import java.util.Objects;
import java.io.IOException;
import net.minecraft.util.datafix.DataFixTypes;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.nbt.Tag;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.Locale;
import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.ChunkPos;
import java.util.Iterator;
import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixer;
import java.util.List;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.nbt.CompoundTag;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.Set;
import java.util.Map;
import net.minecraft.world.level.chunk.storage.LegacyTagFixer;

public class LegacyStructureDataHandler implements LegacyTagFixer
{
    public static final int LAST_MONOLYTH_STRUCTURE_DATA_VERSION = 1493;
    private static final Map<String, String> CURRENT_TO_LEGACY_MAP;
    private static final Map<String, String> LEGACY_TO_CURRENT_MAP;
    private static final Set<String> OLD_STRUCTURE_REGISTRY_KEYS;
    private final boolean hasLegacyData;
    private final Map<String, Long2ObjectMap<CompoundTag>> dataMap;
    private final Map<String, StructureFeatureIndexSavedData> indexMap;
    private final DimensionDataStorage dimensionDataStorage;
    private final List<String> legacyKeys;
    private final List<String> currentKeys;
    private final DataFixer dataFixer;
    private boolean cachesInitialized;
    
    public LegacyStructureDataHandler(final DimensionDataStorage dimensionDataStorage, final List<String> legacyKeys, final List<String> currentKeys, final DataFixer dataFixer) {
        this.dataMap = (Map<String, Long2ObjectMap<CompoundTag>>)Maps.newHashMap();
        this.indexMap = (Map<String, StructureFeatureIndexSavedData>)Maps.newHashMap();
        this.dimensionDataStorage = dimensionDataStorage;
        this.legacyKeys = legacyKeys;
        this.currentKeys = currentKeys;
        this.dataFixer = dataFixer;
        boolean flag = false;
        for (final String string : this.currentKeys) {
            flag |= (this.dataMap.get(string) != null);
        }
        this.hasLegacyData = flag;
    }
    
    @Override
    public void markChunkDone(final ChunkPos chunkPos) {
        final long packedChunkPos = chunkPos.toLong();
        for (final String string : this.legacyKeys) {
            final StructureFeatureIndexSavedData structureFeatureIndexSavedData = this.indexMap.get(string);
            if (structureFeatureIndexSavedData != null && structureFeatureIndexSavedData.hasUnhandledIndex(packedChunkPos)) {
                structureFeatureIndexSavedData.removeIndex(packedChunkPos);
            }
        }
    }
    
    @Override
    public int targetDataVersion() {
        return 1493;
    }
    
    @Override
    public CompoundTag applyFix(CompoundTag tag) {
        if (!this.cachesInitialized && this.dimensionDataStorage != null) {
            this.populateCaches(this.dimensionDataStorage);
        }
        final int dataVersion = NbtUtils.getDataVersion(tag);
        if (dataVersion < 1493) {
            tag = MCDataConverter.convertTag(MCTypeRegistry.CHUNK, tag, dataVersion, 1493);
            if (tag.getCompound("Level").flatMap(compoundTag -> compoundTag.getBoolean("hasLegacyStructureData")).orElse(false)) {
                tag = this.updateFromLegacy(tag);
            }
        }
        return tag;
    }
    
    private CompoundTag updateFromLegacy(CompoundTag tag) {
        final CompoundTag compoundOrEmpty = tag.getCompoundOrEmpty("Level");
        final ChunkPos chunkPos = new ChunkPos(compoundOrEmpty.getIntOr("xPos", 0), compoundOrEmpty.getIntOr("zPos", 0));
        if (this.isUnhandledStructureStart(chunkPos.x, chunkPos.z)) {
            tag = this.updateStructureStart(tag, chunkPos);
        }
        final CompoundTag compoundOrEmpty2 = compoundOrEmpty.getCompoundOrEmpty("Structures");
        final CompoundTag compoundOrEmpty3 = compoundOrEmpty2.getCompoundOrEmpty("References");
        for (final String string : this.currentKeys) {
            final boolean flag = LegacyStructureDataHandler.OLD_STRUCTURE_REGISTRY_KEYS.contains(string.toLowerCase(Locale.ROOT));
            if (!compoundOrEmpty3.getLongArray(string).isPresent() && flag) {
                final int i = 8;
                final LongList list = new LongArrayList();
                for (int i2 = chunkPos.x - 8; i2 <= chunkPos.x + 8; ++i2) {
                    for (int i3 = chunkPos.z - 8; i3 <= chunkPos.z + 8; ++i3) {
                        if (this.hasLegacyStart(i2, i3, string)) {
                            list.add(ChunkPos.asLong(i2, i3));
                        }
                    }
                }
                compoundOrEmpty3.putLongArray(string, list.toLongArray());
            }
        }
        compoundOrEmpty2.put("References", compoundOrEmpty3);
        compoundOrEmpty.put("Structures", compoundOrEmpty2);
        tag.put("Level", compoundOrEmpty);
        return tag;
    }
    
    private boolean hasLegacyStart(final int chunkX, final int chunkZ, final String key) {
        return this.hasLegacyData && this.dataMap.get(key) != null && this.indexMap.get(LegacyStructureDataHandler.CURRENT_TO_LEGACY_MAP.get(key)).hasStartIndex(ChunkPos.asLong(chunkX, chunkZ));
    }
    
    private boolean isUnhandledStructureStart(final int chunkX, final int chunkZ) {
        if (!this.hasLegacyData) {
            return false;
        }
        for (final String string : this.currentKeys) {
            if (this.dataMap.get(string) != null && this.indexMap.get(LegacyStructureDataHandler.CURRENT_TO_LEGACY_MAP.get(string)).hasUnhandledIndex(ChunkPos.asLong(chunkX, chunkZ))) {
                return true;
            }
        }
        return false;
    }
    
    private CompoundTag updateStructureStart(final CompoundTag tag, final ChunkPos chunkPos) {
        final CompoundTag compoundOrEmpty = tag.getCompoundOrEmpty("Level");
        final CompoundTag compoundOrEmpty2 = compoundOrEmpty.getCompoundOrEmpty("Structures");
        final CompoundTag compoundOrEmpty3 = compoundOrEmpty2.getCompoundOrEmpty("Starts");
        for (final String string : this.currentKeys) {
            final Long2ObjectMap<CompoundTag> map = this.dataMap.get(string);
            if (map != null) {
                final long packedChunkPos = chunkPos.toLong();
                if (!this.indexMap.get(LegacyStructureDataHandler.CURRENT_TO_LEGACY_MAP.get(string)).hasUnhandledIndex(packedChunkPos)) {
                    continue;
                }
                final CompoundTag compoundTag = map.get(packedChunkPos);
                if (compoundTag == null) {
                    continue;
                }
                compoundOrEmpty3.put(string, compoundTag);
            }
        }
        compoundOrEmpty2.put("Starts", compoundOrEmpty3);
        compoundOrEmpty.put("Structures", compoundOrEmpty2);
        tag.put("Level", compoundOrEmpty);
        return tag;
    }
    
    private synchronized void populateCaches(final DimensionDataStorage storage) {
        if (!this.cachesInitialized) {
            for (String string : this.legacyKeys) {
                CompoundTag compoundTag = new CompoundTag();
                try {
                    compoundTag = storage.readTagFromDisk(string, DataFixTypes.SAVED_DATA_STRUCTURE_FEATURE_INDICES, 1493).getCompoundOrEmpty("data").getCompoundOrEmpty("Features");
                    if (compoundTag.isEmpty()) {
                        continue;
                    }
                }
                catch (final IOException ex) {}
                compoundTag.forEach((string2, tag) -> {
                    if (tag instanceof final CompoundTag compoundTag2) {
                        final long packedChunkPos = ChunkPos.asLong(compoundTag2.getIntOr("ChunkX", 0), compoundTag2.getIntOr("ChunkZ", 0));
                        final ListTag listOrEmpty = compoundTag2.getListOrEmpty("Children");
                        if (!listOrEmpty.isEmpty()) {
                            final Optional<Object> flatMap;
                            final Optional<Object> optional = flatMap = listOrEmpty.getCompound(0).flatMap(compoundTag2 -> compoundTag2.getString("id"));
                            final Map<String, String> legacy_TO_CURRENT_MAP = LegacyStructureDataHandler.LEGACY_TO_CURRENT_MAP;
                            Objects.requireNonNull(legacy_TO_CURRENT_MAP);
                            flatMap.map((Function<? super Object, ?>)legacy_TO_CURRENT_MAP::get).ifPresent(string3 -> compoundTag1.putString("id", string3));
                        }
                        compoundTag2.getString("id").ifPresent(string3 -> this.dataMap.computeIfAbsent(string3, string4 -> new Long2ObjectOpenHashMap()).put(packedChunkPos, compoundTag1));
                    }
                    return;
                });
                final String string2 = string + "_index";
                final StructureFeatureIndexSavedData structureFeatureIndexSavedData = storage.computeIfAbsent(StructureFeatureIndexSavedData.type(string2));
                if (structureFeatureIndexSavedData.getAll().isEmpty()) {
                    final StructureFeatureIndexSavedData structureFeatureIndexSavedData2 = new StructureFeatureIndexSavedData();
                    this.indexMap.put(string, structureFeatureIndexSavedData2);
                    compoundTag.forEach((string2, tag) -> {
                        if (tag instanceof final CompoundTag compoundTag3) {
                            structureFeatureIndexSavedData1.addIndex(ChunkPos.asLong(compoundTag3.getIntOr("ChunkX", 0), compoundTag3.getIntOr("ChunkZ", 0)));
                        }
                        return;
                    });
                }
                else {
                    this.indexMap.put(string, structureFeatureIndexSavedData);
                }
            }
            this.cachesInitialized = true;
        }
    }
    
    public static Supplier<LegacyTagFixer> getLegacyTagFixer(final ResourceKey<Level> level, final Supplier<DimensionDataStorage> storage, final DataFixer dataFixer) {
        final ResourceKey<LevelStem> stemKey = Registries.levelToLevelStem(level);
        if (stemKey == LevelStem.OVERWORLD) {
            return (Supplier<LegacyTagFixer>)(() -> new LegacyStructureDataHandler(storage.get(), ImmutableList.of("Monument", "Stronghold", "Village", "Mineshaft", "Temple", "Mansion"), ImmutableList.of("Village", "Mineshaft", "Mansion", "Igloo", "Desert_Pyramid", "Jungle_Pyramid", "Swamp_Hut", "Stronghold", "Monument"), dataFixer));
        }
        if (stemKey == LevelStem.NETHER) {
            final List<String> list = ImmutableList.of("Fortress");
            return (Supplier<LegacyTagFixer>)(() -> new LegacyStructureDataHandler(storage.get(), list, list, dataFixer));
        }
        if (stemKey == LevelStem.END) {
            final List<String> list = ImmutableList.of("EndCity");
            return (Supplier<LegacyTagFixer>)(() -> new LegacyStructureDataHandler(storage.get(), list, list, dataFixer));
        }
        return LegacyTagFixer.EMPTY;
    }
    
    static {
        CURRENT_TO_LEGACY_MAP = Util.make((Map<String, String>)Maps.newHashMap(), map -> {
            map.put("Village", "Village");
            map.put("Mineshaft", "Mineshaft");
            map.put("Mansion", "Mansion");
            map.put("Igloo", "Temple");
            map.put("Desert_Pyramid", "Temple");
            map.put("Jungle_Pyramid", "Temple");
            map.put("Swamp_Hut", "Temple");
            map.put("Stronghold", "Stronghold");
            map.put("Monument", "Monument");
            map.put("Fortress", "Fortress");
            map.put("EndCity", "EndCity");
            return;
        });
        LEGACY_TO_CURRENT_MAP = Util.make((Map<String, String>)Maps.newHashMap(), map -> {
            map.put("Iglu", "Igloo");
            map.put("TeDP", "Desert_Pyramid");
            map.put("TeJP", "Jungle_Pyramid");
            map.put("TeSH", "Swamp_Hut");
            return;
        });
        OLD_STRUCTURE_REGISTRY_KEYS = Set.of(new String[] { "pillager_outpost", "mineshaft", "mansion", "jungle_pyramid", "desert_pyramid", "igloo", "ruined_portal", "shipwreck", "swamp_hut", "stronghold", "monument", "ocean_ruin", "fortress", "endcity", "buried_treasure", "village", "nether_fossil", "bastion_remnant" });
    }
}
