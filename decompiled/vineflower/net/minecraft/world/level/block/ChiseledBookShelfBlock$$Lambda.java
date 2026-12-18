package net.minecraft.world.level.block;

import java.util.function.Consumer;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

// $VF: synthetic class
final class ChiseledBookShelfBlock$$Lambda implements Consumer {
   private final StateDefinition.Builder arg$1;

   private ChiseledBookShelfBlock$$Lambda(StateDefinition.Builder var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      ChiseledBookShelfBlock.lambda$createBlockStateDefinition$0(this.arg$1, (BooleanProperty)var1);
   }
}
