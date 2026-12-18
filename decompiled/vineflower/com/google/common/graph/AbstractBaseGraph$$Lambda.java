package com.google.common.graph;

import com.google.common.base.Supplier;

// $VF: synthetic class
final class AbstractBaseGraph$$Lambda implements Supplier {
   private final Object arg$1;

   private AbstractBaseGraph$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return AbstractBaseGraph.lambda$nodeInvalidatableSet$1(this.arg$1);
   }
}
