package net.minecraft.core;

import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.tags.TagKey;

// $VF: synthetic class
final class MappedRegistry$3$$Lambda implements BiConsumer {
   private final Map arg$1;

   private MappedRegistry$3$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      <unrepresentable>.lambda$apply$0(this.arg$1, (TagKey)var1, (HolderSet.Named)var2);
   }
}
