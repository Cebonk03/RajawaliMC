package net.minecraft.world.level.levelgen.feature;

import java.util.function.Function;

// $VF: synthetic class
final class ConfiguredFeature$$Lambda implements Function {
   private ConfiguredFeature$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Feature)var1).configuredCodec();
   }
}
