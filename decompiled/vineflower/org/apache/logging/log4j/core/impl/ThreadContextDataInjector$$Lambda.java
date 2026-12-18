package org.apache.logging.log4j.core.impl;

import java.util.List;
import java.util.function.Consumer;
import org.apache.logging.log4j.core.util.ContextDataProvider;

// $VF: synthetic class
final class ThreadContextDataInjector$$Lambda implements Consumer {
   private final List arg$1;

   private ThreadContextDataInjector$$Lambda(List var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.add((ContextDataProvider)var1);
   }
}
