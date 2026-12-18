package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.util.ComponentUtils;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V101 {
   private static final int VERSION = 101;

   private static void updateLine(MapType data, String path) {
      String textString = data.getString(path);
      if (textString != null) {
         data.setString(path, ComponentUtils.convertFromLenient(textString));
      }
   }

   public static void register() {
      MCTypeRegistry.TILE_ENTITY.addConverterForId("Sign", new DataConverter<MapType, MapType>(101) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            V101.updateLine(data, "Text1");
            V101.updateLine(data, "Text2");
            V101.updateLine(data, "Text3");
            V101.updateLine(data, "Text4");
            return null;
         }
      });
      MCTypeRegistry.ENTITY.addConverterForId("Villager", new DataConverter<MapType, MapType>(101) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            data.setBoolean("CanPickUpLoot", true);
            return null;
         }
      });
   }

   private V101() {
   }
}
