package net.minecraft.commands;

import java.util.function.BooleanSupplier;

// $VF: synthetic class
final class CommandSourceStack$$Lambda implements BooleanSupplier {
   private final CommandSourceStack arg$1;
   private final String arg$2;

   private CommandSourceStack$$Lambda(CommandSourceStack var1, String var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public boolean getAsBoolean() {
      return this.arg$1.lambda$hasPermission$0(this.arg$2);
   }
}
