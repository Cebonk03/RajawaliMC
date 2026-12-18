package org.jline.keymap;

import java.util.Deque;
import java.util.function.IntConsumer;

// $VF: synthetic class
final class BindingReader$$Lambda implements IntConsumer {
   private final Deque arg$1;

   private BindingReader$$Lambda(Deque var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(int var1) {
      this.arg$1.addLast(var1);
   }
}
