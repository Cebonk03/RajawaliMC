package org.bukkit.craftbukkit.legacy;

import java.util.function.BiFunction;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.legacy.fieldrename.FieldRenameData;
import org.bukkit.craftbukkit.util.ApiVersion;

// $VF: synthetic class
final class FieldRename$$Lambda implements BiFunction {
   private final FieldRenameData arg$1;

   private FieldRename$$Lambda(FieldRenameData var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return this.arg$1.getReplacement((NamespacedKey)var1, (ApiVersion)var2);
   }
}
