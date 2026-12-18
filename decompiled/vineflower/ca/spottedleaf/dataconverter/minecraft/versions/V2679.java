package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V2679 {
   private static final int VERSION = 2679;

   public static void register() {
      MCTypeRegistry.BLOCK_STATE.addStructureConverter(new DataConverter<MapType, MapType>(2679) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            if (!"minecraft:cauldron".equals(data.getString("Name"))) {
               return null;
            } else {
               MapType properties = data.getMap("Properties");
               if (properties == null) {
                  return null;
               } else if (properties.getString("level", "0").equals("0")) {
                  data.remove("Properties");
                  return null;
               } else {
                  data.setString("Name", "minecraft:water_cauldron");
                  return null;
               }
            }
         }
      });
   }

   private V2679() {
   }
}
