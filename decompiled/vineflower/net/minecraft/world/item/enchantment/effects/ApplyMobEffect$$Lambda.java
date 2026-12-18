package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function5;
import net.minecraft.core.HolderSet;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.enchantment.LevelBasedValue;

// $VF: synthetic class
final class ApplyMobEffect$$Lambda implements Function5 {
   private ApplyMobEffect$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new ApplyMobEffect((HolderSet<MobEffect>)var1, (LevelBasedValue)var2, (LevelBasedValue)var3, (LevelBasedValue)var4, (LevelBasedValue)var5);
   }
}
