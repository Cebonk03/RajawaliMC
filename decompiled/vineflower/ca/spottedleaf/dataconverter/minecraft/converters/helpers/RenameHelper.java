package ca.spottedleaf.dataconverter.minecraft.converters.helpers;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class RenameHelper {
   public static void renameKeys(MapType data, Function<String, String> renamer) {
      if (data != null) {
         List<String> newKeys = null;
         List<Object> newValues = null;
         boolean needsRename = false;

         for (String key : data.keys()) {
            String renamed = renamer.apply(key);
            if (renamed != null) {
               newKeys = new ArrayList<>();
               newValues = new ArrayList<>();
               newValues.add(data.getGeneric(key));
               newKeys.add(renamed);
               data.remove(key);
               needsRename = true;
               break;
            }
         }

         if (needsRename) {
            for (String key : new ArrayList<>(data.keys())) {
               String renamed = renamer.apply(key);
               if (renamed != null) {
                  newValues.add(data.getGeneric(key));
                  newKeys.add(renamed);
                  data.remove(key);
               }
            }

            int i = 0;

            for (int len = newKeys.size(); i < len; i++) {
               String key = newKeys.get(i);
               Object value = newValues.get(i);
               data.setGeneric(key, value);
            }
         }
      }
   }

   public static boolean renameSingle(MapType data, String fromKey, String toKey) {
      if (data == null) {
         return false;
      } else {
         Object value = data.getGeneric(fromKey);
         if (value != null) {
            data.remove(fromKey);
            data.setGeneric(toKey, value);
            return true;
         } else {
            return false;
         }
      }
   }

   public static void renameString(MapType data, String key, Function<String, String> renamer) {
      if (data != null) {
         String value = data.getString(key);
         if (value != null) {
            String renamed = renamer.apply(value);
            if (renamed != null) {
               data.setString(key, renamed);
            }
         }
      }
   }

   public static void renameListMapItems(MapType data, String listPath, String mapPath, Function<String, String> renamer) {
      if (data != null) {
         ListType list = data.getListUnchecked(listPath);
         if (list != null) {
            int i = 0;

            for (int len = list.size(); i < len; i++) {
               renameString(list.getMap(i, null), mapPath, renamer);
            }
         }
      }
   }

   private RenameHelper() {
   }
}
