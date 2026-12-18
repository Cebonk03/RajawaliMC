package net.minecraft.nbt;

import java.util.function.Function;

// $VF: synthetic class
final class TagParser$$Lambda implements Function {
   private TagParser$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((CompoundTag)var1).toString();
   }
}
