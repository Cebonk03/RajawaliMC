package org.apache.logging.log4j.core.impl;

import java.util.function.Supplier;

// $VF: synthetic class
final class ContextDataInjectorFactory$$Lambda implements Supplier {
   private ContextDataInjectorFactory$$Lambda() {
   }

   @Override
   public Object get() {
      return ContextDataInjectorFactory.createDefaultInjector();
   }
}
