package net.minecraft.nbt;

import java.util.Map.Entry;
import java.util.function.Function;

// $VF: synthetic class
final class NbtOps$1$$Lambda implements Function {
   private final <unrepresentable> arg$1;

   private NbtOps$1$$Lambda(<unrepresentable> var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$entries$0((Entry)var1);
   }
}
