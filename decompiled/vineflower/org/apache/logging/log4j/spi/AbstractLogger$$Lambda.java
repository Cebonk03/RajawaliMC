package org.apache.logging.log4j.spi;

import java.util.function.Supplier;
import org.apache.logging.log4j.internal.DefaultLogBuilder;

// $VF: synthetic class
final class AbstractLogger$$Lambda implements Supplier {
   private AbstractLogger$$Lambda() {
   }

   @Override
   public Object get() {
      return new DefaultLogBuilder();
   }
}
