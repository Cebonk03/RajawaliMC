package net.minecraft.world.entity.ai.village.poi;

import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class PoiTypes$$Lambda implements Consumer {
   private final Holder arg$1;

   private PoiTypes$$Lambda(Holder var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      PoiTypes.lambda$registerBlockStates$4(this.arg$1, (BlockState)var1);
   }
}
