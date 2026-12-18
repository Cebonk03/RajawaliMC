package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.util.ComponentUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V3564 {
   private static final int VERSION = 3564;

   public static void register() {
      DataConverter<MapType, MapType> converter = new DataConverter<MapType, MapType>(3564) {
         private static final String[] LEGACY_FIELDS = new String[]{
            "Text1", "Text2", "Text3", "Text4", "FilteredText1", "FilteredText2", "FilteredText3", "FilteredText4", "Color", "GlowingText"
         };

         private static void updateText(MapType text) {
            if (text != null) {
               if (text.getBoolean("_filtered_correct", false)) {
                  text.remove("_filtered_correct");
               } else {
                  ListType filteredMessages = text.getList("filtered_messages", ObjectType.STRING);
                  if (filteredMessages != null && filteredMessages.size() != 0) {
                     ListType messages = text.getList("messages", ObjectType.STRING);
                     ListType newFilteredList = filteredMessages.getTypeUtil().createEmptyList();
                     boolean newFilteredIsEmpty = true;
                     int i = 0;

                     for (int len = filteredMessages.size(); i < len; i++) {
                        String filtered = filteredMessages.getString(i);
                        String message = messages != null && i < messages.size() ? messages.getString(i) : ComponentUtils.EMPTY;
                        String newFiltered = ComponentUtils.EMPTY.equals(filtered) ? message : filtered;
                        newFilteredList.addString(newFiltered);
                        newFilteredIsEmpty = newFilteredIsEmpty && ComponentUtils.EMPTY.equals(newFiltered);
                     }

                     if (newFilteredIsEmpty) {
                        text.remove("filtered_messages");
                     } else {
                        text.setList("filtered_messages", newFilteredList);
                     }
                  }
               }
            }
         }

         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            updateText(data.getMap("front_text"));
            updateText(data.getMap("back_text"));

            for (String toRemove : LEGACY_FIELDS) {
               data.remove(toRemove);
            }

            return null;
         }
      };
      MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:sign", converter);
      MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:hanging_sign", converter);
   }

   private V3564() {
   }
}
