package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V2967 {
   private static final int VERSION = 2967;

   public static void register() {
      MCTypeRegistry.WORLD_GEN_SETTINGS.addStructureConverter(new DataConverter<MapType, MapType>(2967) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType dimensions = data.getMap("dimensions");
            if (dimensions == null) {
               return null;
            }

            for (String dimension : dimensions.keys()) {
               MapType dimensionData = dimensions.getMap(dimension);
               if (dimensionData != null) {
                  MapType generator = dimensionData.getMap("generator");
                  if (generator != null) {
                     MapType settings = generator.getMap("settings");
                     if (settings != null) {
                        MapType structures = settings.getMap("structures");
                        if (structures != null) {
                           for (String structureKey : structures.keys()) {
                              structures.getMap(structureKey).setString("type", "minecraft:random_spread");
                           }

                           MapType stronghold = structures.getMap("stronghold");
                           stronghold.setString("type", "minecraft:concentric_rings");
                           structures.setMap("minecraft:stronghold", stronghold.copy());
                        }
                     }
                  }
               }
            }

            return null;
         }
      });
   }

   private V2967() {
   }
}
