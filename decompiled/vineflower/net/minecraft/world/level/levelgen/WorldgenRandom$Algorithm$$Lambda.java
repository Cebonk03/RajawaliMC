package net.minecraft.world.level.levelgen;

import java.util.function.LongFunction;

// $VF: synthetic class
final class WorldgenRandom$Algorithm$$Lambda implements LongFunction {
   private WorldgenRandom$Algorithm$$Lambda() {
   }

   @Override
   public Object apply(long var1) {
      return new XoroshiroRandomSource(var1);
   }
}
