package net.minecraft.world.level.chunk;

import com.google.common.base.Supplier;
import java.util.function.Function;
import net.minecraft.world.level.biome.BiomeSource;

// $VF: synthetic class
final class ChunkGenerator$$Lambda implements Supplier {
   private final BiomeSource arg$1;
   private final Function arg$2;

   private ChunkGenerator$$Lambda(BiomeSource var1, Function var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return ChunkGenerator.lambda$new$2(this.arg$1, this.arg$2);
   }
}
