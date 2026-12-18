package net.minecraft.world.item.consume_effects;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.effect.MobEffectInstance;

// $VF: synthetic class
final class ApplyStatusEffectsConsumeEffect$$Lambda implements BiFunction {
   private ApplyStatusEffectsConsumeEffect$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ApplyStatusEffectsConsumeEffect((List<MobEffectInstance>)var1, (Float)var2);
   }
}
