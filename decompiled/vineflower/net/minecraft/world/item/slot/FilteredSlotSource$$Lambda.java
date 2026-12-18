package net.minecraft.world.item.slot;

import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.ItemPredicate;

// $VF: synthetic class
final class FilteredSlotSource$$Lambda implements BiFunction {
   private FilteredSlotSource$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new FilteredSlotSource((SlotSource)var1, (ItemPredicate)var2);
   }
}
