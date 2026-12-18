package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.util.ComponentUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V1803 {
   public static final int VERSION = 1803;

   public static void register() {
      MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(1803) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType tag = data.getMap("tag");
            if (tag == null) {
               return null;
            }

            MapType display = tag.getMap("display");
            if (display == null) {
               return null;
            }

            ListType lore = display.getList("Lore", ObjectType.STRING);
            if (lore == null) {
               return null;
            }

            int i = 0;

            for (int len = lore.size(); i < len; i++) {
               lore.setString(i, ComponentUtils.createPlainTextComponent(lore.getString(i)));
            }

            return null;
         }
      });
   }

   private V1803() {
   }
}
