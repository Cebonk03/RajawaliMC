package org.apache.logging.log4j.util;

import java.lang.StackWalker.StackFrame;
import java.util.function.Function;

// $VF: synthetic class
final class StackLocator$$Lambda implements Function {
   private StackLocator$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((StackFrame)var1).getDeclaringClass();
   }
}
