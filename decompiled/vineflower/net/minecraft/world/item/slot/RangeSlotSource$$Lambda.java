package net.minecraft.world.item.slot;

import java.util.function.BiFunction;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.level.storage.loot.LootContextArg;

// $VF: synthetic class
final class RangeSlotSource$$Lambda implements BiFunction {
   private RangeSlotSource$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new RangeSlotSource((LootContextArg<Object>)var1, (SlotRange)var2);
   }
}
