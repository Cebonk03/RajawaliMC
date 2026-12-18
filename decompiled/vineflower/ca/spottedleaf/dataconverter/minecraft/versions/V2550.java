package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.apache.commons.lang3.math.NumberUtils;

public final class V2550 {
   private static final int VERSION = 2550;
   private static final Map<String, V2550.StructureFeatureConfiguration> DEFAULTS = new HashMap<>(
      ImmutableMap.builder()
         .put("minecraft:village", new V2550.StructureFeatureConfiguration(32, 8, 10387312))
         .put("minecraft:desert_pyramid", new V2550.StructureFeatureConfiguration(32, 8, 14357617))
         .put("minecraft:igloo", new V2550.StructureFeatureConfiguration(32, 8, 14357618))
         .put("minecraft:jungle_pyramid", new V2550.StructureFeatureConfiguration(32, 8, 14357619))
         .put("minecraft:swamp_hut", new V2550.StructureFeatureConfiguration(32, 8, 14357620))
         .put("minecraft:pillager_outpost", new V2550.StructureFeatureConfiguration(32, 8, 165745296))
         .put("minecraft:monument", new V2550.StructureFeatureConfiguration(32, 5, 10387313))
         .put("minecraft:endcity", new V2550.StructureFeatureConfiguration(20, 11, 10387313))
         .put("minecraft:mansion", new V2550.StructureFeatureConfiguration(80, 20, 10387319))
         .build()
   );

   public static void register() {
      MCTypeRegistry.WORLD_GEN_SETTINGS
         .addStructureConverter(
            new DataConverter<MapType, MapType>(2550) {
               public MapType convert(MapType data, long sourceVersion, long toVersion) {
                  long seed = data.getLong("RandomSeed");
                  String generatorName = data.getString("generatorName");
                  if (generatorName != null) {
                     generatorName = generatorName.toLowerCase(Locale.ROOT);
                  }

                  String legacyCustomOptions = data.getString("legacy_custom_options");
                  if (legacyCustomOptions == null) {
                     legacyCustomOptions = "customized".equals(generatorName) ? data.getString("generatorOptions") : null;
                  }

                  boolean caves = false;
                  MapType generator;
                  if (!"customized".equals(generatorName) && generatorName != null) {
                     switch (generatorName) {
                        case "flat":
                           MapType generatorOptions = data.getMap("generatorOptions");
                           MapType structures = V2550.fixFlatStructures(generatorOptions);
                           MapType settings = Types.NBT.createEmptyMap();
                           generator = Types.NBT.createEmptyMap();
                           generator.setString("type", "minecraft:flat");
                           generator.setMap("settings", settings);
                           settings.setMap("structures", structures);
                           ListType layers = generatorOptions.getList("layers", ObjectType.MAP);
                           if (layers == null) {
                              layers = Types.NBT.createEmptyList();
                              int[] heights = new int[]{1, 2, 1};
                              String[] blocks = new String[]{"minecraft:bedrock", "minecraft:dirt", "minecraft:grass_block"};

                              for (int i = 0; i < 3; i++) {
                                 MapType layer = Types.NBT.createEmptyMap();
                                 layer.setInt("height", heights[i]);
                                 layer.setString("block", blocks[i]);
                                 layers.addMap(layer);
                              }
                           }

                           settings.setList("layers", layers);
                           settings.setString("biome", generatorOptions.getString("biome", "minecraft:plains"));
                           break;
                        case "debug_all_block_states":
                           generator = Types.NBT.createEmptyMap();
                           generator.setString("type", "minecraft:debug");
                           break;
                        case "buffet":
                           MapType generatorOptions = data.getMap("generatorOptions");
                           MapType chunkGenerator = generatorOptions == null ? null : generatorOptions.getMap("chunk_generator");
                           String chunkGeneratorType = chunkGenerator == null ? null : chunkGenerator.getString("type");
                           String newType;
                           if ("minecraft:caves".equals(chunkGeneratorType)) {
                              newType = "minecraft:caves";
                              caves = true;
                           } else if ("minecraft:floating_islands".equals(chunkGeneratorType)) {
                              newType = "minecraft:floating_islands";
                           } else {
                              newType = "minecraft:overworld";
                           }

                           MapType biomeSource = generatorOptions == null ? null : generatorOptions.getMap("biome_source");
                           if (biomeSource == null) {
                              biomeSource = Types.NBT.createEmptyMap();
                              biomeSource.setString("type", "minecraft:fixed");
                           }

                           if ("minecraft:fixed".equals(biomeSource.getString("type"))) {
                              MapType options = biomeSource.getMap("options");
                              ListType biomes = options == null ? null : options.getList("biomes", ObjectType.STRING);
                              String biome = biomes != null && biomes.size() != 0 ? biomes.getString(0) : "minecraft:ocean";
                              biomeSource.remove("options");
                              biomeSource.setString("biome", biome);
                           }

                           generator = V2550.noise(seed, newType, biomeSource);
                           break;
                        default:
                           boolean defaultGen = generatorName.equals("default");
                           boolean default11Gen = generatorName.equals("default_1_1") || defaultGen && data.getInt("generatorVersion") == 0;
                           boolean amplified = generatorName.equals("amplified");
                           boolean largeBiomes = generatorName.equals("largebiomes");
                           generator = V2550.noise(
                              seed, amplified ? "minecraft:amplified" : "minecraft:overworld", V2550.vanillaBiomeSource(seed, default11Gen, largeBiomes)
                           );
                     }
                  } else {
                     generator = V2550.defaultOverworld(seed);
                  }

                  boolean mapFeatures = data.getBoolean("MapFeatures", true);
                  boolean bonusChest = data.getBoolean("BonusChest", false);
                  MapType ret = Types.NBT.createEmptyMap();
                  ret.setLong("seed", seed);
                  ret.setBoolean("generate_features", mapFeatures);
                  ret.setBoolean("bonus_chest", bonusChest);
                  ret.setMap("dimensions", V2550.vanillaLevels(seed, generator, caves));
                  if (legacyCustomOptions != null) {
                     ret.setString("legacy_custom_options", legacyCustomOptions);
                  }

                  return ret;
               }
            }
         );
   }

   public static MapType noise(long seed, String worldType, MapType biomeSource) {
      MapType ret = Types.NBT.createEmptyMap();
      ret.setString("type", "minecraft:noise");
      ret.setMap("biome_source", biomeSource);
      ret.setLong("seed", seed);
      ret.setString("settings", worldType);
      return ret;
   }

   public static MapType vanillaBiomeSource(long seed, boolean default11Gen, boolean largeBiomes) {
      MapType ret = Types.NBT.createEmptyMap();
      ret.setString("type", "minecraft:vanilla_layered");
      ret.setLong("seed", seed);
      ret.setBoolean("large_biomes", largeBiomes);
      if (default11Gen) {
         ret.setBoolean("legacy_biome_init_layer", default11Gen);
      }

      return ret;
   }

   public static MapType fixFlatStructures(MapType generatorOptions) {
      int distance = 32;
      int spread = 3;
      int count = 128;
      boolean stronghold = false;
      Map<String, V2550.StructureFeatureConfiguration> newStructures = new HashMap<>();
      if (generatorOptions == null) {
         stronghold = true;
         newStructures.put("minecraft:village", DEFAULTS.get("minecraft:village"));
      }

      MapType oldStructures = generatorOptions == null ? null : generatorOptions.getMap("structures");
      if (oldStructures != null) {
         for (String structureName : oldStructures.keys()) {
            MapType structureValues = oldStructures.getMap(structureName);
            if (structureValues != null) {
               for (String structureValueKey : structureValues.keys()) {
                  String structureValue = structureValues.getString(structureValueKey);
                  if ("stronghold".equals(structureName)) {
                     stronghold = true;
                     switch (structureValueKey) {
                        case "distance":
                           distance = getInt(structureValue, distance, 1);
                           break;
                        case "spread":
                           spread = getInt(structureValue, spread, 1);
                           break;
                        case "count":
                           count = getInt(structureValue, count, 1);
                     }
                  } else {
                     switch (structureValueKey) {
                        case "distance":
                           switch (structureName) {
                              case "village":
                                 setSpacing(newStructures, "minecraft:village", structureValue, 9);
                                 break;
                              case "biome_1":
                                 setSpacing(newStructures, "minecraft:desert_pyramid", structureValue, 9);
                                 setSpacing(newStructures, "minecraft:igloo", structureValue, 9);
                                 setSpacing(newStructures, "minecraft:jungle_pyramid", structureValue, 9);
                                 setSpacing(newStructures, "minecraft:swamp_hut", structureValue, 9);
                                 setSpacing(newStructures, "minecraft:pillager_outpost", structureValue, 9);
                                 break;
                              case "endcity":
                                 setSpacing(newStructures, "minecraft:endcity", structureValue, 1);
                                 break;
                              case "mansion":
                                 setSpacing(newStructures, "minecraft:mansion", structureValue, 1);
                           }
                        case "separation":
                           if ("oceanmonument".equals(structureName)) {
                              V2550.StructureFeatureConfiguration structure = newStructures.getOrDefault(
                                 "minecraft:monument", DEFAULTS.get("minecraft:monument")
                              );
                              int newSpacing = getInt(structureValue, structure.separation, 1);
                              newStructures.put("minecraft:monument", new V2550.StructureFeatureConfiguration(newSpacing, structure.separation, structure.salt));
                           }
                           break;
                        case "spacing":
                           if ("oceanmonument".equals(structureName)) {
                              setSpacing(newStructures, "minecraft:monument", structureValue, 1);
                           }
                     }
                  }
               }
            }
         }
      }

      MapType ret = Types.NBT.createEmptyMap();
      MapType structuresSerialized = Types.NBT.createEmptyMap();
      ret.setMap("structures", structuresSerialized);

      for (String key : newStructures.keySet()) {
         structuresSerialized.setMap(key, newStructures.get(key).serialize());
      }

      if (stronghold) {
         MapType strongholdData = Types.NBT.createEmptyMap();
         ret.setMap("stronghold", strongholdData);
         strongholdData.setInt("distance", distance);
         strongholdData.setInt("spread", spread);
         strongholdData.setInt("count", count);
      }

      return ret;
   }

   public static MapType vanillaLevels(long seed, MapType generator, boolean caves) {
      MapType ret = Types.NBT.createEmptyMap();
      MapType overworld = Types.NBT.createEmptyMap();
      MapType nether = Types.NBT.createEmptyMap();
      MapType end = Types.NBT.createEmptyMap();
      ret.setMap("minecraft:overworld", overworld);
      ret.setMap("minecraft:the_nether", nether);
      ret.setMap("minecraft:the_end", end);
      overworld.setString("type", caves ? "minecraft:overworld_caves" : "minecraft:overworld");
      overworld.setMap("generator", generator);
      nether.setString("type", "minecraft:the_nether");
      MapType netherBiomeSource = Types.NBT.createEmptyMap();
      netherBiomeSource.setString("type", "minecraft:multi_noise");
      netherBiomeSource.setLong("seed", seed);
      netherBiomeSource.setString("preset", "minecraft:nether");
      nether.setMap("generator", noise(seed, "minecraft:nether", netherBiomeSource));
      end.setString("type", "minecraft:the_end");
      MapType endBiomeSource = Types.NBT.createEmptyMap();
      endBiomeSource.setString("type", "minecraft:the_end");
      endBiomeSource.setLong("seed", seed);
      end.setMap("generator", noise(seed, "minecraft:end", endBiomeSource));
      return ret;
   }

   public static MapType defaultOverworld(long seed) {
      return noise(seed, "minecraft:overworld", vanillaBiomeSource(seed, false, false));
   }

   private static int getInt(String value, int dfl) {
      return NumberUtils.toInt(value, dfl);
   }

   private static int getInt(String value, int dfl, int minVal) {
      return Math.max(minVal, getInt(value, dfl));
   }

   private static void setSpacing(Map<String, V2550.StructureFeatureConfiguration> structures, String structureName, String value, int minVal) {
      V2550.StructureFeatureConfiguration structure = structures.getOrDefault(structureName, DEFAULTS.get(structureName));
      int newSpacing = getInt(value, structure.spacing, minVal);
      structures.put(structureName, new V2550.StructureFeatureConfiguration(newSpacing, structure.separation, structure.salt));
   }

   private V2550() {
   }

   private record StructureFeatureConfiguration(int spacing, int separation, int salt) {
      public MapType serialize() {
         MapType ret = Types.NBT.createEmptyMap();
         ret.setInt("spacing", this.spacing);
         ret.setInt("separation", this.separation);
         ret.setInt("salt", this.salt);
         return ret;
      }
   }
}
