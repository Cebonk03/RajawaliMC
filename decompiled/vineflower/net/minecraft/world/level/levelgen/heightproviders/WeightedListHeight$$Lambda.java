package net.minecraft.world.level.levelgen.heightproviders;

import java.util.function.Function;
import net.minecraft.util.random.WeightedList;

// $VF: synthetic class
final class WeightedListHeight$$Lambda implements Function {
   private WeightedListHeight$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new WeightedListHeight((WeightedList<HeightProvider>)var1);
   }
}
