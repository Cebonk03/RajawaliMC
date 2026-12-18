package net.minecraft.util.parsing.packrat;

import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

// $VF: synthetic class
final class DelayedException$$Lambda implements DelayedException {
   private final DynamicCommandExceptionType arg$1;
   private final String arg$2;

   private DelayedException$$Lambda(DynamicCommandExceptionType var1, String var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Exception create(String var1, int var2) {
      return DelayedException.lambda$create$1(this.arg$1, this.arg$2, var1, var2);
   }
}
