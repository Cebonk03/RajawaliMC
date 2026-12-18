package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.Locale;

public final class V816 {
   private static final int VERSION = 816;

   public static void register() {
      MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(816) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            String lang = data.getString("lang");
            if (lang != null) {
               data.setString("lang", lang.toLowerCase(Locale.ROOT));
            }

            return null;
         }
      });
   }

   private V816() {
   }
}
