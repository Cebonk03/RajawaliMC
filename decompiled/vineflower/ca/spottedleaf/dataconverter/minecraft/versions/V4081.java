package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4081 {
   private static final int VERSION = 4081;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("minecraft:salmon", new DataConverter<MapType, MapType>(4081) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            if ("large".equals(data.getString("type"))) {
               return null;
            }

            data.setString("type", "medium");
            return null;
         }
      });
   }

   private V4081() {
   }
}
