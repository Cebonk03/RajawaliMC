package net.minecraft.world.level.block.grower;

import java.util.Map;
import java.util.function.Function;

// $VF: synthetic class
final class TreeGrower$$Lambda implements Function {
   private final Map arg$1;

   private TreeGrower$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.get((String)var1);
   }
}
