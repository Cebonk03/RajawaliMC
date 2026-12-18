package com.google.common.base;

import java.util.Iterator;

// $VF: synthetic class
final class Splitter$$Lambda implements Splitter.Strategy {
   private final CharMatcher arg$1;

   private Splitter$$Lambda(CharMatcher var1) {
      this.arg$1 = var1;
   }

   @Override
   public Iterator iterator(Splitter var1, CharSequence var2) {
      return Splitter.lambda$on$0(this.arg$1, var1, var2);
   }
}
