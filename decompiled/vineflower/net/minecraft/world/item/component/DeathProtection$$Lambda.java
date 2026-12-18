package net.minecraft.world.item.component;

import java.util.List;
import java.util.function.Function;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

// $VF: synthetic class
final class DeathProtection$$Lambda implements Function {
   private DeathProtection$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new DeathProtection((List<ConsumeEffect>)var1);
   }
}
