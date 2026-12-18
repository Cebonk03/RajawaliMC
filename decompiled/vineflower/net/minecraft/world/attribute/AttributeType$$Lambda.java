package net.minecraft.world.attribute;

import com.google.common.collect.ImmutableBiMap;
import java.util.function.Function;
import net.minecraft.world.attribute.modifier.AttributeModifier;

// $VF: synthetic class
final class AttributeType$$Lambda implements Function {
   private final ImmutableBiMap arg$1;

   private AttributeType$$Lambda(ImmutableBiMap var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.get((AttributeModifier)var1);
   }
}
