package net.minecraft.world.level.block.state;

import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.block.state.properties.Property;

// $VF: synthetic class
final class StateDefinition$$Lambda implements Function {
   private final List arg$1;
   private final Property arg$2;

   private StateDefinition$$Lambda(List var1, Property var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return StateDefinition.lambda$new$1(this.arg$1, this.arg$2, (Comparable)var1);
   }
}
