package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

// $VF: synthetic class
final class TrapDoorBlock$$Lambda implements BiFunction {
   private TrapDoorBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new TrapDoorBlock((BlockSetType)var1, (BlockBehaviour.Properties)var2);
   }
}
