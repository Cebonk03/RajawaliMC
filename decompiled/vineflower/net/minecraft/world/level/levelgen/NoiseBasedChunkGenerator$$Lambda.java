package net.minecraft.world.level.levelgen;

import com.google.common.base.Supplier;
import net.minecraft.core.Holder;

// $VF: synthetic class
final class NoiseBasedChunkGenerator$$Lambda implements Supplier {
   private final Holder arg$1;

   private NoiseBasedChunkGenerator$$Lambda(Holder var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return NoiseBasedChunkGenerator.lambda$new$3(this.arg$1);
   }
}
