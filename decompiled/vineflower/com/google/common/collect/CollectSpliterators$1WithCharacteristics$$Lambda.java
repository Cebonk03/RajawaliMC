package com.google.common.collect;

import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;

// $VF: synthetic class
final class CollectSpliterators$1WithCharacteristics$$Lambda implements IntConsumer {
   private final Consumer arg$1;
   private final IntFunction arg$2;

   private CollectSpliterators$1WithCharacteristics$$Lambda(Consumer var1, IntFunction var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(int var1) {
      WithCharacteristics.lambda$forEachRemaining$0(this.arg$1, this.arg$2, var1);
   }
}
