package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V2529 {
   private static final int VERSION = 2529;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("minecraft:strider", new DataConverter<MapType, MapType>(2529) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            if (data.getBoolean("NoGravity")) {
               data.setBoolean("NoGravity", false);
            }

            return null;
         }
      });
   }

   private V2529() {
   }
}
