package com.google.common.collect;

import java.util.function.Consumer;
import java.util.function.Function;

// $VF: synthetic class
final class CollectSpliterators$1$$Lambda implements Consumer {
   private final Consumer arg$1;
   private final Function arg$2;

   private CollectSpliterators$1$$Lambda(Consumer var1, Function var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      <unrepresentable>.lambda$forEachRemaining$0(this.arg$1, this.arg$2, var1);
   }
}
