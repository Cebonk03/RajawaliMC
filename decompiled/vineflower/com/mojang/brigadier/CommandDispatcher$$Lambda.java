package com.mojang.brigadier;

import com.mojang.brigadier.tree.CommandNode;
import java.util.function.Predicate;

// $VF: synthetic class
final class CommandDispatcher$$Lambda implements Predicate {
   private final Object arg$1;

   private CommandDispatcher$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return CommandDispatcher.lambda$getSmartUsage$2(this.arg$1, (CommandNode)var1);
   }
}
