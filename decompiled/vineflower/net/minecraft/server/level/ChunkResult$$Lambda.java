package net.minecraft.server.level;

import java.util.function.Supplier;

// $VF: synthetic class
final class ChunkResult$$Lambda implements Supplier {
   private final String arg$1;

   private ChunkResult$$Lambda(String var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return ChunkResult.lambda$error$0(this.arg$1);
   }
}
