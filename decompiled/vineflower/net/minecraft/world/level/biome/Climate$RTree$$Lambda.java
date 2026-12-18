package net.minecraft.world.level.biome;

import java.util.function.Function;

// $VF: synthetic class
final class Climate$RTree$$Lambda implements Function {
   private final int arg$1;

   private Climate$RTree$$Lambda(int var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return Climate.RTree.lambda$build$2(this.arg$1, (Climate.RTree.SubTree)var1);
   }
}
