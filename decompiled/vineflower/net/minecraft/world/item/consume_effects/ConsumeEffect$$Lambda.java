package net.minecraft.world.item.consume_effects;

import java.util.function.Function;

// $VF: synthetic class
final class ConsumeEffect$$Lambda implements Function {
   private ConsumeEffect$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((ConsumeEffect.Type)var1).streamCodec();
   }
}
