package net.minecraft.world.item.component;

import java.util.SequencedSet;
import java.util.function.BiFunction;
import net.minecraft.core.component.DataComponentType;

// $VF: synthetic class
final class TooltipDisplay$$Lambda implements BiFunction {
   private TooltipDisplay$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new TooltipDisplay((Boolean)var1, (SequencedSet<DataComponentType<?>>)var2);
   }
}
