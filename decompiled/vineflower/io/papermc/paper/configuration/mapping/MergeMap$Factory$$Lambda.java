package io.papermc.paper.configuration.mapping;

import java.lang.reflect.AnnotatedType;
import java.util.Map;

// $VF: synthetic class
final class MergeMap$Factory$$Lambda implements FieldProcessor {
   private final MergeMap arg$1;

   private MergeMap$Factory$$Lambda(MergeMap var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object process(AnnotatedType var1, Object var2, Object var3) {
      return MergeMap.Factory.lambda$make$0(this.arg$1, var1, (Map)var2, (Map)var3);
   }
}
