package net.minecraft.world.attribute;

import java.util.function.Function;

// $VF: synthetic class
final class EnvironmentAttribute$$Lambda implements Function {
   private final AttributeRange arg$1;

   private EnvironmentAttribute$$Lambda(AttributeRange var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.validate(var1);
   }
}
