package net.minecraft.world.effect;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;

// $VF: synthetic class
final class MobEffectInstance$$Lambda implements BiFunction {
   private MobEffectInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new MobEffectInstance((Holder<MobEffect>)var1, (MobEffectInstance.Details)var2);
   }
}
