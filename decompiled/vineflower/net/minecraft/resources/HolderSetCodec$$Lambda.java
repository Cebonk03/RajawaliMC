package net.minecraft.resources;

import com.mojang.datafixers.util.Pair;
import java.util.function.Function;
import net.minecraft.core.HolderSet;

// $VF: synthetic class
final class HolderSetCodec$$Lambda implements Function {
   private final Pair arg$1;

   private HolderSetCodec$$Lambda(Pair var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return HolderSetCodec.lambda$decode$2(this.arg$1, (HolderSet)var1);
   }
}
