package io.papermc.paper.adventure;

import java.util.function.Function;

// $VF: synthetic class
final class WrapperAwareSerializer$$Lambda implements Function {
   private final Object arg$1;

   private WrapperAwareSerializer$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return WrapperAwareSerializer.lambda$deserialize$1(this.arg$1, (String)var1);
   }
}
