package io.papermc.paper;

import java.time.Instant;
import java.util.function.Function;

// $VF: synthetic class
final class ServerBuildInfoImpl$$Lambda implements Function {
   private ServerBuildInfoImpl$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return Instant.parse((String & CharSequence)var1);
   }
}
