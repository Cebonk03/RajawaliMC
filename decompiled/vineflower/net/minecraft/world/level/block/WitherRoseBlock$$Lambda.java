package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class WitherRoseBlock$$Lambda implements BiFunction {
   private WitherRoseBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new WitherRoseBlock((SuspiciousStewEffects)var1, (BlockBehaviour.Properties)var2);
   }
}
