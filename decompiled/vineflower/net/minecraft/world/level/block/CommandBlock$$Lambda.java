package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class CommandBlock$$Lambda implements BiFunction {
   private CommandBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new CommandBlock((Boolean)var1, (BlockBehaviour.Properties)var2);
   }
}
