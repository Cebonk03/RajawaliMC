package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.enchantment.LevelBasedValue;

// $VF: synthetic class
final class DamageEntity$$Lambda implements Function3 {
   private DamageEntity$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new DamageEntity((LevelBasedValue)var1, (LevelBasedValue)var2, (Holder<DamageType>)var3);
   }
}
