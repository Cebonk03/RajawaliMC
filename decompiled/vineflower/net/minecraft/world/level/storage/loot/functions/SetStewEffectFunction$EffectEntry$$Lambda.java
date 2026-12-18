package net.minecraft.world.level.storage.loot.functions;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

// $VF: synthetic class
final class SetStewEffectFunction$EffectEntry$$Lambda implements BiFunction {
   private SetStewEffectFunction$EffectEntry$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SetStewEffectFunction.EffectEntry((Holder<MobEffect>)var1, (NumberProvider)var2);
   }
}
