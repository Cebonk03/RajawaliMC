package ca.spottedleaf.dataconverter.util;

import ca.spottedleaf.dataconverter.types.MapType;
import net.minecraft.resources.Identifier;

public final class NamespaceUtil {
   private NamespaceUtil() {
   }

   public static void enforceForPath(MapType data, String path) {
      if (data != null) {
         String id = data.getString(path);
         if (id != null) {
            String replace = correctNamespaceOrNull(id);
            if (replace != null) {
               data.setString(path, replace);
            }
         }
      }
   }

   public static String correctNamespace(String value) {
      if (value == null) {
         return null;
      }

      Identifier resourceLocation = Identifier.tryParse(value);
      return resourceLocation != null ? resourceLocation.toString() : value;
   }

   public static String correctNamespaceOrNull(String value) {
      if (value == null) {
         return null;
      }

      String correct = correctNamespace(value);
      return correct.equals(value) ? null : correct;
   }
}
