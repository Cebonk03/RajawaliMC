package net.minecraft.world;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

// $VF: synthetic class
final class RandomSequence$$Lambda implements Function {
   private RandomSequence$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new RandomSequence((XoroshiroRandomSource)var1);
   }
}
