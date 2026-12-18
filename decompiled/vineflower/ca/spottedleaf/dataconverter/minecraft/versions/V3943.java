package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3943 {
   private static final int VERSION = 3943;

   public static void register() {
      MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(3943) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            String oldRange = data.getString("menuBackgroundBlurriness", "0.5");

            int newRange;
            try {
               newRange = (int)Math.round(Double.parseDouble(oldRange) * 10.0);
            } catch (NumberFormatException ex) {
               newRange = 5;
            }

            data.setString("menuBackgroundBlurriness", Integer.toString(newRange));
            return null;
         }
      });
   }

   private V3943() {
   }
}
