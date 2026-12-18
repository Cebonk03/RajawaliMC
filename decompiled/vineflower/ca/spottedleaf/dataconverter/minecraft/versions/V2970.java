package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import org.slf4j.Logger;

public final class V2970 {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int VERSION = 2970;
   private static final Map<String, V2970.BiomeRemap> CONVERSION_MAP = new HashMap<>(
      ImmutableMap.builder()
         .put(
            "mineshaft",
            V2970.BiomeRemap.create(
               Map.of(List.of("minecraft:badlands", "minecraft:eroded_badlands", "minecraft:wooded_badlands"), "minecraft:mineshaft_mesa"),
               "minecraft:mineshaft"
            )
         )
         .put(
            "shipwreck",
            V2970.BiomeRemap.create(Map.of(List.of("minecraft:beach", "minecraft:snowy_beach"), "minecraft:shipwreck_beached"), "minecraft:shipwreck")
         )
         .put(
            "ocean_ruin",
            V2970.BiomeRemap.create(
               Map.of(List.of("minecraft:warm_ocean", "minecraft:lukewarm_ocean", "minecraft:deep_lukewarm_ocean"), "minecraft:ocean_ruin_warm"),
               "minecraft:ocean_ruin_cold"
            )
         )
         .put(
            "village",
            V2970.BiomeRemap.create(
               Map.of(
                  List.of("minecraft:desert"),
                  "minecraft:village_desert",
                  List.of("minecraft:savanna"),
                  "minecraft:village_savanna",
                  List.of("minecraft:snowy_plains"),
                  "minecraft:village_snowy",
                  List.of("minecraft:taiga"),
                  "minecraft:village_taiga"
               ),
               "minecraft:village_plains"
            )
         )
         .put(
            "ruined_portal",
            V2970.BiomeRemap.create(
               Map.of(
                  List.of("minecraft:desert"),
                  "minecraft:ruined_portal_desert",
                  List.of(
                     "minecraft:badlands",
                     "minecraft:eroded_badlands",
                     "minecraft:wooded_badlands",
                     "minecraft:windswept_hills",
                     "minecraft:windswept_forest",
                     "minecraft:windswept_gravelly_hills",
                     "minecraft:savanna_plateau",
                     "minecraft:windswept_savanna",
                     "minecraft:stony_shore",
                     "minecraft:meadow",
                     "minecraft:frozen_peaks",
                     "minecraft:jagged_peaks",
                     "minecraft:stony_peaks",
                     "minecraft:snowy_slopes"
                  ),
                  "minecraft:ruined_portal_mountain",
                  List.of("minecraft:bamboo_jungle", "minecraft:jungle", "minecraft:sparse_jungle"),
                  "minecraft:ruined_portal_jungle",
                  List.of(
                     "minecraft:deep_frozen_ocean",
                     "minecraft:deep_cold_ocean",
                     "minecraft:deep_ocean",
                     "minecraft:deep_lukewarm_ocean",
                     "minecraft:frozen_ocean",
                     "minecraft:ocean",
                     "minecraft:cold_ocean",
                     "minecraft:lukewarm_ocean",
                     "minecraft:warm_ocean"
                  ),
                  "minecraft:ruined_portal_ocean"
               ),
               "minecraft:ruined_portal"
            )
         )
         .put("pillager_outpost", V2970.BiomeRemap.create("minecraft:pillager_outpost"))
         .put("mansion", V2970.BiomeRemap.create("minecraft:mansion"))
         .put("jungle_pyramid", V2970.BiomeRemap.create("minecraft:jungle_pyramid"))
         .put("desert_pyramid", V2970.BiomeRemap.create("minecraft:desert_pyramid"))
         .put("igloo", V2970.BiomeRemap.create("minecraft:igloo"))
         .put("swamp_hut", V2970.BiomeRemap.create("minecraft:swamp_hut"))
         .put("stronghold", V2970.BiomeRemap.create("minecraft:stronghold"))
         .put("monument", V2970.BiomeRemap.create("minecraft:monument"))
         .put("fortress", V2970.BiomeRemap.create("minecraft:fortress"))
         .put("endcity", V2970.BiomeRemap.create("minecraft:end_city"))
         .put("buried_treasure", V2970.BiomeRemap.create("minecraft:buried_treasure"))
         .put("nether_fossil", V2970.BiomeRemap.create("minecraft:nether_fossil"))
         .put("bastion_remnant", V2970.BiomeRemap.create("minecraft:bastion_remnant"))
         .build()
   );

   public static void register() {
      MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(2970) {
         private static Object2IntOpenHashMap<String> countBiomes(MapType chunk) {
            ListType sections = chunk.getList("sections", ObjectType.MAP);
            if (sections == null) {
               return null;
            }

            Object2IntOpenHashMap<String> ret = new Object2IntOpenHashMap<>();
            int i = 0;

            for (int len = sections.size(); i < len; i++) {
               MapType section = sections.getMap(i);
               MapType biomes = section.getMap("biomes");
               if (biomes != null) {
                  ListType palette = biomes.getList("palette", ObjectType.STRING);
                  if (palette != null) {
                     int k = 0;

                     for (int len2 = palette.size(); k < len2; k++) {
                        ret.addTo(palette.getString(k), 1);
                     }
                  }
               }
            }

            return ret;
         }

         private static String getStructureConverted(String id, Object2IntOpenHashMap<String> biomeCount) {
            id = id.toLowerCase(Locale.ROOT);
            V2970.BiomeRemap remap = V2970.CONVERSION_MAP.get(id);
            if (remap == null) {
               return null;
            }

            if (remap.biomeToNewStructure != null && biomeCount != null) {
               Object2IntOpenHashMap<String> remapCount = new Object2IntOpenHashMap<>();
               Iterator<Object2IntMap.Entry<String>> iterator = biomeCount.object2IntEntrySet().fastIterator();

               while (iterator.hasNext()) {
                  Object2IntMap.Entry<String> entry = iterator.next();
                  String remappedStructure = remap.biomeToNewStructure.get(entry.getKey());
                  if (remappedStructure != null) {
                     remapCount.addTo(remappedStructure, entry.getIntValue());
                  }
               }

               String converted = remap.dfl;
               int maxCount = 0;
               Iterator<Object2IntMap.Entry<String>> iteratorx = remapCount.object2IntEntrySet().fastIterator();

               while (iteratorx.hasNext()) {
                  Object2IntMap.Entry<String> entry = iteratorx.next();
                  int count = entry.getIntValue();
                  if (count > maxCount) {
                     maxCount = count;
                     converted = entry.getKey();
                  }
               }

               return converted;
            } else {
               return remap.dfl;
            }
         }

         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType structures = data.getMap("structures");
            if (structures != null && !structures.isEmpty()) {
               Object2IntOpenHashMap<String> biomeCounts = countBiomes(data);
               MapType starts = structures.getMap("starts");
               MapType references = structures.getMap("References");
               if (starts != null) {
                  MapType newStarts = data.getTypeUtil().createEmptyMap();
                  structures.setMap("starts", newStarts);

                  for (String key : starts.keys()) {
                     MapType value = starts.getMap(key);
                     if (!"INVALID".equals(value.getString("id", "INVALID"))) {
                        String remapped = getStructureConverted(key, biomeCounts);
                        if (remapped == null) {
                           V2970.LOGGER.warn("Encountered unknown structure in dataconverter: " + key);
                        } else {
                           value.setString("id", remapped);
                           newStarts.setMap(remapped, value);
                        }
                     }
                  }
               }

               if (references != null) {
                  MapType newReferences = data.getTypeUtil().createEmptyMap();
                  structures.setMap("References", newReferences);

                  for (String key : references.keys()) {
                     long[] value = references.getLongs(key);
                     if (value.length != 0) {
                        String newKey = getStructureConverted(key, biomeCounts);
                        if (newKey == null) {
                           V2970.LOGGER.warn("Encountered unknown structure reference in dataconverter: " + key);
                        } else {
                           newReferences.setLongs(newKey, value);
                        }
                     }
                  }
               }

               return null;
            } else {
               return null;
            }
         }
      });
   }

   private V2970() {
   }

   private static final class BiomeRemap {
      public final Map<String, String> biomeToNewStructure;
      public final String dfl;

      private BiomeRemap(Map<String, String> biomeToNewStructure, String dfl) {
         this.biomeToNewStructure = biomeToNewStructure;
         this.dfl = dfl;
      }

      public static V2970.BiomeRemap create(String newId) {
         return new V2970.BiomeRemap(null, newId);
      }

      public static V2970.BiomeRemap create(Map<List<String>, String> biomeMap, String newId) {
         Map<String, String> biomeToNewStructure = new HashMap<>();

         for (Entry<List<String>, String> entry : biomeMap.entrySet()) {
            List<String> biomes = entry.getKey();
            String newBiomeStructure = entry.getValue();
            int i = 0;

            for (int len = biomes.size(); i < len; i++) {
               String biome = biomes.get(i);
               if (biomeToNewStructure.putIfAbsent(biome, newBiomeStructure) != null) {
                  throw new IllegalStateException(
                     "Duplicate biome remap: " + biome + " -> " + newBiomeStructure + ", but already mapped to " + biomeToNewStructure.get(biome)
                  );
               }
            }
         }

         return new V2970.BiomeRemap(biomeToNewStructure, newId);
      }
   }
}
