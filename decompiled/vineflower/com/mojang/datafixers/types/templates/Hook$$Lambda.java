package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.families.TypeFamily;

// $VF: synthetic class
final class Hook$$Lambda implements TypeFamily {
   private final Hook arg$1;
   private final TypeFamily arg$2;

   private Hook$$Lambda(Hook var1, TypeFamily var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Type apply(int var1) {
      return this.arg$1.lambda$apply$0(this.arg$2, var1);
   }
}
