package net.minecraft.world.item.slot;

import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;

// $VF: synthetic class
final class ContentsSlotSource$$Lambda implements BiFunction {
   private ContentsSlotSource$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ContentsSlotSource((SlotSource)var1, (ContainerComponentManipulator<?>)var2);
   }
}
