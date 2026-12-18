package net.neoforged.art.internal;

import java.util.concurrent.Callable;
import java.util.function.Function;

// $VF: synthetic class
final class AsyncHelper$$Lambda implements Callable {
   private final Function arg$1;
   private final Object arg$2;

   private AsyncHelper$$Lambda(Function var1, Object var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object call() {
      return AsyncHelper.lambda$null$2(this.arg$1, this.arg$2);
   }
}
