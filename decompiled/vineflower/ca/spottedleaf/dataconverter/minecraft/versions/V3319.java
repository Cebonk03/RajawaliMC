package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3319 {
   private static final int VERSION = 3319;

   public static void register() {
      MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(3319) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            data.setString("onboardAccessibility", "false");
            return null;
         }
      });
   }

   private V3319() {
   }
}
