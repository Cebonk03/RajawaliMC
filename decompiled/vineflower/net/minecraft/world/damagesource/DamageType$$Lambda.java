package net.minecraft.world.damagesource;

import com.mojang.datafixers.util.Function5;

// $VF: synthetic class
final class DamageType$$Lambda implements Function5 {
   private DamageType$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new DamageType((String)var1, (DamageScaling)var2, (Float)var3, (DamageEffects)var4, (DeathMessageType)var5);
   }
}
