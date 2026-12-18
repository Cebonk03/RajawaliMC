package ca.spottedleaf.dataconverter.minecraft.versions;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.function.IntFunction;

// $VF: synthetic class
final class V3087$$Lambda implements IntFunction {
   private final Int2ObjectOpenHashMap arg$1;

   private V3087$$Lambda(Int2ObjectOpenHashMap var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(int var1) {
      return this.arg$1.get(var1);
   }
}
