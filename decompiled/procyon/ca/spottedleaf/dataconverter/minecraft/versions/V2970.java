// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import java.util.List;
import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Locale;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Map;
import org.slf4j.Logger;

public final class V2970
{
    private static final Logger LOGGER;
    private static final int VERSION = 2970;
    private static final Map<String, BiomeRemap> CONVERSION_MAP;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(2970) {
            private static Object2IntOpenHashMap<String> countBiomes(final MapType chunk) {
                final ListType sections = chunk.getList("sections", ObjectType.MAP);
                if (sections == null) {
                    return null;
                }
                final Object2IntOpenHashMap<String> ret = new Object2IntOpenHashMap<String>();
                for (int i = 0, len = sections.size(); i < len; ++i) {
                    final MapType section = sections.getMap(i);
                    final MapType biomes = section.getMap("biomes");
                    if (biomes != null) {
                        final ListType palette = biomes.getList("palette", ObjectType.STRING);
                        if (palette != null) {
                            for (int k = 0, len2 = palette.size(); k < len2; ++k) {
                                ret.addTo(palette.getString(k), 1);
                            }
                        }
                    }
                }
                return ret;
            }
            
            private static String getStructureConverted(String id, final Object2IntOpenHashMap<String> biomeCount) {
                id = id.toLowerCase(Locale.ROOT);
                final BiomeRemap remap = V2970.CONVERSION_MAP.get(id);
                if (remap == null) {
                    return null;
                }
                if (remap.biomeToNewStructure == null || biomeCount == null) {
                    return remap.dfl;
                }
                final Object2IntOpenHashMap<String> remapCount = new Object2IntOpenHashMap<String>();
                final Iterator<Object2IntMap.Entry<String>> iterator = biomeCount.object2IntEntrySet().fastIterator();
                while (iterator.hasNext()) {
                    final Object2IntMap.Entry<String> entry = iterator.next();
                    final String remappedStructure = remap.biomeToNewStructure.get(entry.getKey());
                    if (remappedStructure != null) {
                        remapCount.addTo(remappedStructure, entry.getIntValue());
                    }
                }
                String converted = remap.dfl;
                int maxCount = 0;
                final Iterator<Object2IntMap.Entry<String>> iterator2 = remapCount.object2IntEntrySet().fastIterator();
                while (iterator2.hasNext()) {
                    final Object2IntMap.Entry<String> entry2 = iterator2.next();
                    final int count = entry2.getIntValue();
                    if (count > maxCount) {
                        maxCount = count;
                        converted = entry2.getKey();
                    }
                }
                return converted;
            }
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType structures = data.getMap("structures");
                if (structures == null || structures.isEmpty()) {
                    return null;
                }
                final Object2IntOpenHashMap<String> biomeCounts = countBiomes(data);
                final MapType starts = structures.getMap("starts");
                final MapType references = structures.getMap("References");
                if (starts != null) {
                    final MapType newStarts = data.getTypeUtil().createEmptyMap();
                    structures.setMap("starts", newStarts);
                    for (String key : starts.keys()) {
                        final MapType value = starts.getMap(key);
                        if ("INVALID".equals(value.getString("id", "INVALID"))) {
                            continue;
                        }
                        final String remapped = getStructureConverted(key, biomeCounts);
                        if (remapped == null) {
                            V2970.LOGGER.warn("Encountered unknown structure in dataconverter: " + key);
                        }
                        else {
                            value.setString("id", remapped);
                            newStarts.setMap(remapped, value);
                        }
                    }
                }
                if (references != null) {
                    final MapType newReferences = data.getTypeUtil().createEmptyMap();
                    structures.setMap("References", newReferences);
                    for (String key : references.keys()) {
                        final long[] value2 = references.getLongs(key);
                        if (value2.length == 0) {
                            continue;
                        }
                        final String newKey = getStructureConverted(key, biomeCounts);
                        if (newKey == null) {
                            V2970.LOGGER.warn("Encountered unknown structure reference in dataconverter: " + key);
                        }
                        else {
                            newReferences.setLongs(newKey, value2);
                        }
                    }
                }
                return null;
            }
        });
    }
    
    private V2970() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CONVERSION_MAP = new HashMap<String, BiomeRemap>(ImmutableMap.builder().put("mineshaft", BiomeRemap.create(Map.of(List.of("minecraft:badlands", "minecraft:eroded_badlands", "minecraft:wooded_badlands"), "minecraft:mineshaft_mesa"), "minecraft:mineshaft")).put("shipwreck", BiomeRemap.create(Map.of(List.of("minecraft:beach", "minecraft:snowy_beach"), "minecraft:shipwreck_beached"), "minecraft:shipwreck")).put("ocean_ruin", BiomeRemap.create(Map.of(List.of("minecraft:warm_ocean", "minecraft:lukewarm_ocean", "minecraft:deep_lukewarm_ocean"), "minecraft:ocean_ruin_warm"), "minecraft:ocean_ruin_cold")).put("village", BiomeRemap.create(Map.of(List.of("minecraft:desert"), "minecraft:village_desert", List.of("minecraft:savanna"), "minecraft:village_savanna", List.of("minecraft:snowy_plains"), "minecraft:village_snowy", List.of("minecraft:taiga"), "minecraft:village_taiga"), "minecraft:village_plains")).put("ruined_portal", BiomeRemap.create(Map.of(List.of("minecraft:desert"), "minecraft:ruined_portal_desert", List.of(new String[] { "minecraft:badlands", "minecraft:eroded_badlands", "minecraft:wooded_badlands", "minecraft:windswept_hills", "minecraft:windswept_forest", "minecraft:windswept_gravelly_hills", "minecraft:savanna_plateau", "minecraft:windswept_savanna", "minecraft:stony_shore", "minecraft:meadow", "minecraft:frozen_peaks", "minecraft:jagged_peaks", "minecraft:stony_peaks", "minecraft:snowy_slopes" }), "minecraft:ruined_portal_mountain", List.of("minecraft:bamboo_jungle", "minecraft:jungle", "minecraft:sparse_jungle"), "minecraft:ruined_portal_jungle", List.of("minecraft:deep_frozen_ocean", "minecraft:deep_cold_ocean", "minecraft:deep_ocean", "minecraft:deep_lukewarm_ocean", "minecraft:frozen_ocean", "minecraft:ocean", "minecraft:cold_ocean", "minecraft:lukewarm_ocean", "minecraft:warm_ocean"), "minecraft:ruined_portal_ocean"), "minecraft:ruined_portal")).put("pillager_outpost", BiomeRemap.create("minecraft:pillager_outpost")).put("mansion", BiomeRemap.create("minecraft:mansion")).put("jungle_pyramid", BiomeRemap.create("minecraft:jungle_pyramid")).put("desert_pyramid", BiomeRemap.create("minecraft:desert_pyramid")).put("igloo", BiomeRemap.create("minecraft:igloo")).put("swamp_hut", BiomeRemap.create("minecraft:swamp_hut")).put("stronghold", BiomeRemap.create("minecraft:stronghold")).put("monument", BiomeRemap.create("minecraft:monument")).put("fortress", BiomeRemap.create("minecraft:fortress")).put("endcity", BiomeRemap.create("minecraft:end_city")).put("buried_treasure", BiomeRemap.create("minecraft:buried_treasure")).put("nether_fossil", BiomeRemap.create("minecraft:nether_fossil")).put("bastion_remnant", BiomeRemap.create("minecraft:bastion_remnant")).build());
    }
    
    private static final class BiomeRemap
    {
        public final Map<String, String> biomeToNewStructure;
        public final String dfl;
        
        private BiomeRemap(final Map<String, String> biomeToNewStructure, final String dfl) {
            this.biomeToNewStructure = biomeToNewStructure;
            this.dfl = dfl;
        }
        
        public static BiomeRemap create(final String newId) {
            return new BiomeRemap(null, newId);
        }
        
        public static BiomeRemap create(final Map<List<String>, String> biomeMap, final String newId) {
            final Map<String, String> biomeToNewStructure = new HashMap<String, String>();
            for (final Map.Entry<List<String>, String> entry : biomeMap.entrySet()) {
                final List<String> biomes = entry.getKey();
                final String newBiomeStructure = entry.getValue();
                for (int i = 0, len = biomes.size(); i < len; ++i) {
                    final String biome = biomes.get(i);
                    if (biomeToNewStructure.putIfAbsent(biome, newBiomeStructure) != null) {
                        throw new IllegalStateException("Duplicate biome remap: " + biome + " -> " + newBiomeStructure + ", but already mapped to " + (String)biomeToNewStructure.get(biome));
                    }
                }
            }
            return new BiomeRemap(biomeToNewStructure, newId);
        }
    }
}
