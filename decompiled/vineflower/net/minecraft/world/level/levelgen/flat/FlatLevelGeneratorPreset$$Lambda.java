package net.minecraft.world.level.levelgen.flat;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;

// $VF: synthetic class
final class FlatLevelGeneratorPreset$$Lambda implements BiFunction {
   private FlatLevelGeneratorPreset$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new FlatLevelGeneratorPreset((Holder<Item>)var1, (FlatLevelGeneratorSettings)var2);
   }
}
