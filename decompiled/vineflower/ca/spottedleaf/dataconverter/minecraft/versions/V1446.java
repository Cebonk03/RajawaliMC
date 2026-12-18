package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1446 {
   private static final int VERSION = 1446;

   public static void register() {
      MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(1446) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            for (String key : data.keys()) {
               if (key.startsWith("key_")) {
                  String value = data.getString(key);
                  if (!value.startsWith("key.mouse") && !value.startsWith("scancode.")) {
                     data.setString(key, "key.keyboard." + value.substring("key.".length()));
                  }
               }
            }

            return null;
         }
      });
   }

   private V1446() {
   }
}
