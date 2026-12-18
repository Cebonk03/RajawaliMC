package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.List;
import java.util.function.Function;

// $VF: synthetic class
final class AllOfPredicate$$Lambda implements Function {
   private AllOfPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new AllOfPredicate((List<BlockPredicate>)var1);
   }
}
