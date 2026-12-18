package net.minecraft.world.attribute.modifier;

import net.minecraft.util.ARGB;

// $VF: synthetic class
final class ColorModifier$$Lambda implements ColorModifier.ArgbModifier {
   private ColorModifier$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return ARGB.multiply((Integer)var1, (Integer)var2);
   }
}
