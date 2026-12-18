package net.minecraft.world.level.block.entity;

import java.util.function.BiPredicate;
import net.minecraft.world.item.ItemStack;

// $VF: synthetic class
final class HopperBlockEntity$$Lambda implements BiPredicate {
   private HopperBlockEntity$$Lambda() {
   }

   @Override
   public boolean test(Object var1, Object var2) {
      return HopperBlockEntity.lambda$static$3((ItemStack)var1, (Integer)var2);
   }
}
