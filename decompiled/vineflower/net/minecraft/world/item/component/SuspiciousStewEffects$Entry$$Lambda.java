package net.minecraft.world.item.component;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

// $VF: synthetic class
final class SuspiciousStewEffects$Entry$$Lambda implements BiFunction {
   private SuspiciousStewEffects$Entry$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SuspiciousStewEffects.Entry((Holder<MobEffect>)var1, (Integer)var2);
   }
}
