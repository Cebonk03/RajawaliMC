package co.aikar.timings;

import java.util.function.Function;

// $VF: synthetic class
final class TimingsManager$$Lambda implements Function {
   private TimingsManager$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new TimingHandler((TimingIdentifier)var1);
   }
}
