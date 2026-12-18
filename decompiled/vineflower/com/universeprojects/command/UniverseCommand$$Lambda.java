package com.universeprojects.command;

import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;

// $VF: synthetic class
final class UniverseCommand$$Lambda implements Predicate {
   private UniverseCommand$$Lambda() {
   }

   @Override
   public boolean test(Object var1) {
      return UniverseCommand.lambda$registerCommand$2((CommandSourceStack)var1);
   }
}
