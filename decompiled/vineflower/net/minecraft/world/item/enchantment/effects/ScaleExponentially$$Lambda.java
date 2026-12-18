package net.minecraft.world.item.enchantment.effects;

import java.util.function.BiFunction;
import net.minecraft.world.item.enchantment.LevelBasedValue;

// $VF: synthetic class
final class ScaleExponentially$$Lambda implements BiFunction {
   private ScaleExponentially$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ScaleExponentially((LevelBasedValue)var1, (LevelBasedValue)var2);
   }
}
