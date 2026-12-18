package net.minecraft.world.attribute;

import java.util.function.Function;
import net.minecraft.world.attribute.modifier.AttributeModifier;

// $VF: synthetic class
final class EnvironmentAttributeMap$Entry$$Lambda implements Function {
   private final AttributeModifier arg$1;

   private EnvironmentAttributeMap$Entry$$Lambda(AttributeModifier var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return EnvironmentAttributeMap.Entry.lambda$createFullCodec$5(this.arg$1, var1);
   }
}
