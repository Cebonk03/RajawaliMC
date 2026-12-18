package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V505 {
   private static final int VERSION = 505;

   public static void register() {
      MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(505) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            data.setString("useVbo", "true");
            return null;
         }
      });
   }

   private V505() {
   }
}
