package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3201 {
   private static final int VERSION = 3201;

   public static void register() {
      MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(3201) {
         private static void fixList(MapType data, String target) {
            if (data != null) {
               String curr = data.getString(target);
               if (curr != null) {
                  data.setString(target, curr.replace("\"programer_art\"", "\"programmer_art\""));
               }
            }
         }

         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            fixList(data, "resourcePacks");
            fixList(data, "incompatibleResourcePacks");
            return null;
         }
      });
   }

   private V3201() {
   }
}
