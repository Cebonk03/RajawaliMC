package net.minecraft.commands.synchronization;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.commands.CommandBuildContext;

// $VF: synthetic class
final class SingletonArgumentInfo$$Lambda implements Function {
   private final Supplier arg$1;

   private SingletonArgumentInfo$$Lambda(Supplier var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return SingletonArgumentInfo.lambda$contextFree$0(this.arg$1, (CommandBuildContext)var1);
   }
}
