package net.minecraft.world.level.storage.loot.functions;

import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.world.level.block.state.properties.Property;

// $VF: synthetic class
final class CopyBlockState$$Lambda implements Predicate {
   private CopyBlockState$$Lambda() {
   }

   @Override
   public boolean test(Object var1) {
      return Objects.nonNull((Property)var1);
   }
}
