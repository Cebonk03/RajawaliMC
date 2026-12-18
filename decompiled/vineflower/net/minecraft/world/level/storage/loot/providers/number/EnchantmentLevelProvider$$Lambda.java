package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.Function;
import net.minecraft.world.item.enchantment.LevelBasedValue;

// $VF: synthetic class
final class EnchantmentLevelProvider$$Lambda implements Function {
   private EnchantmentLevelProvider$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new EnchantmentLevelProvider((LevelBasedValue)var1);
   }
}
