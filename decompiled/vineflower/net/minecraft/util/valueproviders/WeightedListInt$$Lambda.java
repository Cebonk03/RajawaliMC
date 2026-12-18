package net.minecraft.util.valueproviders;

import java.util.function.Function;
import net.minecraft.util.random.WeightedList;

// $VF: synthetic class
final class WeightedListInt$$Lambda implements Function {
   private WeightedListInt$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new WeightedListInt((WeightedList<IntProvider>)var1);
   }
}
