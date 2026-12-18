package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V2551 {
   private static final int VERSION = 2551;

   public static void register() {
      MCTypeRegistry.WORLD_GEN_SETTINGS.addStructureWalker(2551, (data, fromVersion, toVersion) -> {
         MapType dimensions = data.getMap("dimensions");
         if (dimensions == null) {
            return null;
         }

         for (String dimension : dimensions.keys()) {
            MapType dimensionData = dimensions.getMap(dimension);
            if (dimensionData != null) {
               MapType generator = dimensionData.getMap("generator");
               if (generator != null) {
                  String type = generator.getString("type");
                  if (type != null) {
                     switch (type) {
                        case "minecraft:flat":
                           MapType settings = generator.getMap("settings");
                           if (settings == null) {
                              break;
                           }

                           WalkerUtils.convert(MCTypeRegistry.BIOME, settings, "biome", fromVersion, toVersion);
                           ListType layers = settings.getList("layers", ObjectType.MAP);
                           if (layers == null) {
                              break;
                           }

                           int i = 0;

                           for (int len = layers.size(); i < len; i++) {
                              WalkerUtils.convert(MCTypeRegistry.BLOCK_NAME, layers.getMap(i), "block", fromVersion, toVersion);
                           }
                           break;
                        case "minecraft:noise":
                           MapType settings = generator.getMap("settings");
                           if (settings != null) {
                              WalkerUtils.convert(MCTypeRegistry.BLOCK_NAME, settings, "default_block", fromVersion, toVersion);
                              WalkerUtils.convert(MCTypeRegistry.BLOCK_NAME, settings, "default_fluid", fromVersion, toVersion);
                           }

                           MapType biomeSource = generator.getMap("biome_source");
                           if (biomeSource != null) {
                              String biomeSourceType = biomeSource.getString("type", "");
                              switch (biomeSourceType) {
                                 case "minecraft:fixed":
                                    WalkerUtils.convert(MCTypeRegistry.BIOME, biomeSource, "biome", fromVersion, toVersion);
                                    break;
                                 case "minecraft:multi_noise":
                                    ListType biomes = biomeSource.getList("biomes", ObjectType.MAP);
                                    if (biomes == null) {
                                       break;
                                    }

                                    int i = 0;

                                    for (int len = biomes.size(); i < len; i++) {
                                       WalkerUtils.convert(MCTypeRegistry.BIOME, biomes.getMap(i), "biome", fromVersion, toVersion);
                                    }
                                    break;
                                 case "minecraft:checkerboard":
                                    WalkerUtils.convertList(MCTypeRegistry.BIOME, biomeSource, "biomes", fromVersion, toVersion);
                              }
                           }
                     }
                  }
               }
            }
         }

         return null;
      });
   }

   private V2551() {
   }
}
