package net.minecraft.world.level.block.state;

import java.util.function.Function;
import net.minecraft.world.item.DyeColor;

// $VF: synthetic class
final class BlockBehaviour$Properties$$Lambda implements Function {
   private final DyeColor arg$1;

   private BlockBehaviour$Properties$$Lambda(DyeColor var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return BlockBehaviour.Properties.lambda$mapColor$10(this.arg$1, (BlockState)var1);
   }
}
