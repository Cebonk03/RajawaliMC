package net.minecraft.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import java.util.function.Function;

// $VF: synthetic class
final class ExtraCodecs$4$$Lambda implements Function {
   private final DataResult arg$1;
   private final Function arg$2;

   private ExtraCodecs$4$$Lambda(DataResult var1, Function var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return <unrepresentable>.lambda$apply$0(this.arg$1, this.arg$2, (Pair)var1);
   }
}
