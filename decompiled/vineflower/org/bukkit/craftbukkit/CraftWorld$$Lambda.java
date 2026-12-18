package org.bukkit.craftbukkit;

import java.util.function.Function;
import org.bukkit.World;

// $VF: synthetic class
final class CraftWorld$$Lambda implements Function {
   private CraftWorld$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((World)var1).getUID();
   }
}
