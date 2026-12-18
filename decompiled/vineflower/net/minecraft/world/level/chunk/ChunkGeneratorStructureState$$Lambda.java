package net.minecraft.world.level.chunk;

import com.google.common.base.Stopwatch;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Holder;

// $VF: synthetic class
final class ChunkGeneratorStructureState$$Lambda implements Function {
   private final Stopwatch arg$1;
   private final Holder arg$2;

   private ChunkGeneratorStructureState$$Lambda(Stopwatch var1, Holder var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return ChunkGeneratorStructureState.lambda$generateRingPositions$6(this.arg$1, this.arg$2, (List)var1);
   }
}
