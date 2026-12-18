package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class FlowerBlock$$Lambda implements BiFunction {
   private FlowerBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new FlowerBlock((SuspiciousStewEffects)var1, (BlockBehaviour.Properties)var2);
   }
}
