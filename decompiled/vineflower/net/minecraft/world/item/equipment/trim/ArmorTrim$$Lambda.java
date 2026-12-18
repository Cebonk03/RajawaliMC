package net.minecraft.world.item.equipment.trim;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;

// $VF: synthetic class
final class ArmorTrim$$Lambda implements BiFunction {
   private ArmorTrim$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ArmorTrim((Holder<TrimMaterial>)var1, (Holder<TrimPattern>)var2);
   }
}
