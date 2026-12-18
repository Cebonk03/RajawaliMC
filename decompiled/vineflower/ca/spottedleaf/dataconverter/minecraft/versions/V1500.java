package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1500 {
   private static final int VERSION = 1500;

   public static void register() {
      MCTypeRegistry.TILE_ENTITY.addConverterForId("DUMMY", new DataConverter<MapType, MapType>(1500) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            data.setBoolean("keepPacked", true);
            return null;
         }
      });
   }

   private V1500() {
   }
}
