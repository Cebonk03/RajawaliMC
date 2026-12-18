package org.bukkit.craftbukkit.persistence;

import java.util.function.Function;

// $VF: synthetic class
final class CraftPersistentDataTypeRegistry$$Lambda implements Function {
   private final CraftPersistentDataTypeRegistry arg$1;

   private CraftPersistentDataTypeRegistry$$Lambda(CraftPersistentDataTypeRegistry var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.createAdapter((Class)var1);
   }
}
