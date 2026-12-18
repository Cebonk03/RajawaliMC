package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1948 {
   private static final int VERSION = 1948;

   public static void register() {
      MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:white_banner", new DataConverter<MapType, MapType>(1948) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType tag = data.getMap("tag");
            if (tag == null) {
               return null;
            }

            MapType display = tag.getMap("display");
            if (display == null) {
               return null;
            }

            String name = display.getString("Name");
            if (name == null) {
               return null;
            }

            display.setString("Name", name.replace("\"translate\":\"block.minecraft.illager_banner\"", "\"translate\":\"block.minecraft.ominous_banner\""));
            return null;
         }
      });
   }

   private V1948() {
   }
}
