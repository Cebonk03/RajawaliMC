package net.minecraft.world.level.levelgen.feature.stateproviders;

import java.util.function.Function;

// $VF: synthetic class
final class BlockStateProvider$$Lambda implements Function {
   private BlockStateProvider$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((BlockStateProviderType)var1).codec();
   }
}
