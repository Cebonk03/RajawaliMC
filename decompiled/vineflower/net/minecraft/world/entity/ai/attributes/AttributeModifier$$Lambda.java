package net.minecraft.world.entity.ai.attributes;

import com.mojang.datafixers.util.Function3;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class AttributeModifier$$Lambda implements Function3 {
   private AttributeModifier$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new AttributeModifier((Identifier)var1, (Double)var2, (AttributeModifier.Operation)var3);
   }
}
