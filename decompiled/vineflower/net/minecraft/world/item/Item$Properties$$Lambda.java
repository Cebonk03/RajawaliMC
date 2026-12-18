package net.minecraft.world.item;

import net.minecraft.resources.DependantName;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class Item$Properties$$Lambda implements DependantName {
   private Item$Properties$$Lambda() {
   }

   @Override
   public Object get(ResourceKey var1) {
      return var1.identifier();
   }
}
