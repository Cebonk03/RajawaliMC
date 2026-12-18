package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V700 {
   private static final int VERSION = 700;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("Guardian", new DataConverter<MapType, MapType>(700) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            if (data.getBoolean("Elder")) {
               data.setString("id", "ElderGuardian");
            }

            data.remove("Elder");
            return null;
         }
      });
   }

   private V700() {
   }
}
