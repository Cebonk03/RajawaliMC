package net.minecraft.world.item.consume_effects;

import java.util.function.Function;
import net.minecraft.core.HolderSet;
import net.minecraft.world.effect.MobEffect;

// $VF: synthetic class
final class RemoveStatusEffectsConsumeEffect$$Lambda implements Function {
   private RemoveStatusEffectsConsumeEffect$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new RemoveStatusEffectsConsumeEffect((HolderSet<MobEffect>)var1);
   }
}
