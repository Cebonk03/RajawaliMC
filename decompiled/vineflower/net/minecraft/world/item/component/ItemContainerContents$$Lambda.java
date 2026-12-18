package net.minecraft.world.item.component;

import com.google.common.base.Predicate;
import net.minecraft.world.item.ItemStack;

// $VF: synthetic class
final class ItemContainerContents$$Lambda implements Predicate {
   private ItemContainerContents$$Lambda() {
   }

   @Override
   public boolean apply(Object var1) {
      return ItemContainerContents.lambda$nonEmptyItems$2((ItemStack)var1);
   }
}
