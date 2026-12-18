package com.google.common.collect;

import com.google.common.base.Function;

// $VF: synthetic class
final class StandardTable$RowMap$EntrySet$$Lambda implements Function {
   private final StandardTable arg$1;

   private StandardTable$RowMap$EntrySet$$Lambda(StandardTable var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.row(var1);
   }
}
