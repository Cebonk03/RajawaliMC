package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.List;
import java.util.function.Function;

// $VF: synthetic class
final class AnyOfPredicate$$Lambda implements Function {
   private AnyOfPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new AnyOfPredicate((List<BlockPredicate>)var1);
   }
}
