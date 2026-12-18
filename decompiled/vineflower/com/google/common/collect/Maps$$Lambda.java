package com.google.common.collect;

import com.google.common.base.Function;
import java.util.Map.Entry;

// $VF: synthetic class
final class Maps$$Lambda implements Function {
   private final Maps.EntryTransformer arg$1;

   private Maps$$Lambda(Maps.EntryTransformer var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return Maps.lambda$asEntryToEntryFunction$0(this.arg$1, (Entry)var1);
   }
}
