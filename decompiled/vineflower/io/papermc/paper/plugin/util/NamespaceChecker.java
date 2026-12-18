package io.papermc.paper.plugin.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class NamespaceChecker {
   private static final String[] QUICK_INVALID_NAMESPACES = new String[]{"net.minecraft.", "org.bukkit.", "io.papermc.paper.", "com.destroystokoyo.paper."};

   public static void validateNameSpaceForClassloading(@NotNull String name) throws ClassNotFoundException {
      if (!isValidNameSpace(name)) {
         throw new ClassNotFoundException(name);
      }
   }

   public static boolean isValidNameSpace(@NotNull String name) {
      for (String string : QUICK_INVALID_NAMESPACES) {
         if (name.startsWith(string)) {
            return false;
         }
      }

      return true;
   }
}
