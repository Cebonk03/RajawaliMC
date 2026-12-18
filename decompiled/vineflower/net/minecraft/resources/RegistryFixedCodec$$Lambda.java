package net.minecraft.resources;

import com.mojang.datafixers.util.Pair;
import java.util.function.Function;
import net.minecraft.core.Holder;

// $VF: synthetic class
final class RegistryFixedCodec$$Lambda implements Function {
   private final Pair arg$1;

   private RegistryFixedCodec$$Lambda(Pair var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return RegistryFixedCodec.lambda$decode$7(this.arg$1, (Holder.Reference)var1);
   }
}
