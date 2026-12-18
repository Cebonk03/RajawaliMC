package com.google.common.graph;

import com.google.common.collect.ImmutableSet;
import java.util.Iterator;

// $VF: synthetic class
final class Traverser$$Lambda implements Iterable {
   private final Traverser arg$1;
   private final ImmutableSet arg$2;

   private Traverser$$Lambda(Traverser var1, ImmutableSet var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Iterator iterator() {
      return this.arg$1.lambda$breadthFirst$0(this.arg$2);
   }
}
