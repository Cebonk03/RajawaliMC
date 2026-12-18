package org.bukkit.craftbukkit.persistence;

import java.util.function.Function;

// $VF: synthetic class
final class CraftPersistentDataContainer$$Lambda implements Function {
   private CraftPersistentDataContainer$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((CraftPersistentDataContainer)var1).toTagCompound();
   }
}
