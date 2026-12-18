package net.minecraft.world.timeline;

import java.util.function.Function;
import net.minecraft.util.KeyframeTrack;

// $VF: synthetic class
final class AttributeTrack$$Lambda implements Function {
   private final AttributeTrack arg$1;

   private AttributeTrack$$Lambda(AttributeTrack var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return AttributeTrack.lambda$validatePeriod$2(this.arg$1, (KeyframeTrack)var1);
   }
}
