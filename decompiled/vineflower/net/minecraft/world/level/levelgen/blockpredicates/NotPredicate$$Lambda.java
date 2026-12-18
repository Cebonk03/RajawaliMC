package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.Function;

// $VF: synthetic class
final class NotPredicate$$Lambda implements Function {
   private NotPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new NotPredicate((BlockPredicate)var1);
   }
}
