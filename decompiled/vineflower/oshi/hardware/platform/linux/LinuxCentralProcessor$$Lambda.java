package oshi.hardware.platform.linux;

import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;

// $VF: synthetic class
final class LinuxCentralProcessor$$Lambda implements Function {
   private final Map arg$1;

   private LinuxCentralProcessor$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return LinuxCentralProcessor.lambda$initProcessorCounts$0(this.arg$1, (Entry)var1);
   }
}
