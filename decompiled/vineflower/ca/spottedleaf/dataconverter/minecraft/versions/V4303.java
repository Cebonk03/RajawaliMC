package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4303 {
   private static final int VERSION = 4303;

   public static void register() {
      DataConverter<MapType, MapType> fallConverter = new DataConverter<MapType, MapType>(4303) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            if (!data.hasKey("FallDistance")) {
               return null;
            }

            float fallDistance = data.getFloat("FallDistance", 0.0F);
            data.remove("FallDistance");
            data.setDouble("fall_distance", fallDistance);
            return null;
         }
      };
      MCTypeRegistry.ENTITY.addStructureConverter(fallConverter);
      MCTypeRegistry.PLAYER.addStructureConverter(fallConverter);
   }

   private V4303() {
   }
}
