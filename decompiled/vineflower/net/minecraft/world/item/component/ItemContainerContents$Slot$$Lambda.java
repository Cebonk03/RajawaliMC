package net.minecraft.world.item.component;

import java.util.function.BiFunction;
import net.minecraft.world.item.ItemStack;

// $VF: synthetic class
final class ItemContainerContents$Slot$$Lambda implements BiFunction {
   private ItemContainerContents$Slot$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ItemContainerContents.Slot((Integer)var1, (ItemStack)var2);
   }
}
