package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import java.util.Map.Entry;
import java.util.function.Consumer;

// $VF: synthetic class
final class StructuresBecomeConfiguredFix$Conversion$$Lambda implements Consumer {
   private final ImmutableMap.Builder arg$1;
   private final Entry arg$2;

   private StructuresBecomeConfiguredFix$Conversion$$Lambda(ImmutableMap.Builder var1, Entry var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      StructuresBecomeConfiguredFix.Conversion.lambda$unpack$0(this.arg$1, this.arg$2, (String)var1);
   }
}
