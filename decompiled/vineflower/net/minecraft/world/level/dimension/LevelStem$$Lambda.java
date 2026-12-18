package net.minecraft.world.level.dimension;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.chunk.ChunkGenerator;

// $VF: synthetic class
final class LevelStem$$Lambda implements BiFunction {
   private LevelStem$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new LevelStem((Holder<DimensionType>)var1, (ChunkGenerator)var2);
   }
}
