package org.apache.logging.log4j;

import java.util.function.Function;

// $VF: synthetic class
final class MarkerManager$$Lambda implements Function {
   private MarkerManager$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new MarkerManager.Log4jMarker((String)var1);
   }
}
