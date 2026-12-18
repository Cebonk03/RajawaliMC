package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3093 {
   private static final int VERSION = 3093;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("minecraft:goat", new DataConverter<MapType, MapType>(3093) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            data.setBoolean("HasLeftHorn", true);
            data.setBoolean("HasRightHorn", true);
            return null;
         }
      });
   }

   private V3093() {
   }
}
