package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.util.ComponentUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V165 {
   private static final int VERSION = 165;

   public static void register() {
      MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(165) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            if (!"minecraft:written_book".equals(data.getString("id"))) {
               return null;
            }

            MapType tag = data.getMap("tag");
            if (tag == null) {
               return null;
            }

            ListType pages = tag.getList("pages", ObjectType.STRING);
            if (pages == null) {
               return null;
            }

            int i = 0;

            for (int len = pages.size(); i < len; i++) {
               String page = pages.getString(i);
               pages.setString(i, ComponentUtils.convertFromLenient(page));
            }

            return null;
         }
      });
   }

   private V165() {
   }
}
