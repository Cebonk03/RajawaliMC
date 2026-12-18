package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V2556 {
   public static final int VERSION = 2556;

   public static void register() {
      MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(2556) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            String val = data.getString("fancyGraphics");
            if (val == null) {
               return null;
            }

            data.remove("fancyGraphics");
            data.setString("graphicsMode", "true".equals(val) ? "1" : "0");
            return null;
         }
      });
   }

   private V2556() {
   }
}
