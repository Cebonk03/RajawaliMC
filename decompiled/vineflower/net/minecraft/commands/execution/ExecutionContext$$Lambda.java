package net.minecraft.commands.execution;

import java.util.Deque;

// $VF: synthetic class
final class ExecutionContext$$Lambda implements Frame.FrameControl {
   private final Deque arg$1;

   private ExecutionContext$$Lambda(Deque var1) {
      this.arg$1 = var1;
   }

   @Override
   public void discard() {
      this.arg$1.clear();
   }
}
