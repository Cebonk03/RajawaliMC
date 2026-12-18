package net.minecraft.network.codec;

import com.google.common.base.Supplier;
import java.util.function.UnaryOperator;

// $VF: synthetic class
final class StreamCodec$19$$Lambda implements Supplier {
   private final <unrepresentable> arg$1;
   private final UnaryOperator arg$2;

   private StreamCodec$19$$Lambda(<unrepresentable> var1, UnaryOperator var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$$0(this.arg$2);
   }
}
