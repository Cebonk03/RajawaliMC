package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V147 {
   private static final int VERSION = 147;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("ArmorStand", new DataConverter<MapType, MapType>(147) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            if (data.getBoolean("Silent") && !data.getBoolean("Marker")) {
               data.remove("Silent");
            }

            return null;
         }
      });
   }

   private V147() {
   }
}
