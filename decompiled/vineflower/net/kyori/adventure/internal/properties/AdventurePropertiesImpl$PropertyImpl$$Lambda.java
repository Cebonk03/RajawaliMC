package net.kyori.adventure.internal.properties;

import java.util.function.Function;

// $VF: synthetic class
final class AdventurePropertiesImpl$PropertyImpl$$Lambda implements Function {
   private final AdventurePropertiesImpl.PropertyImpl arg$1;

   private AdventurePropertiesImpl$PropertyImpl$$Lambda(AdventurePropertiesImpl.PropertyImpl var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$value$0((AdventureProperties.DefaultOverrideProvider)var1);
   }
}
