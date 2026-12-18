package io.papermc.paper.adventure.providers;

import java.util.function.Function;
import net.kyori.adventure.text.Component;

// $VF: synthetic class
final class ComponentLoggerProviderImpl$$Lambda implements Function {
   private final ComponentLoggerProviderImpl arg$1;

   private ComponentLoggerProviderImpl$$Lambda(ComponentLoggerProviderImpl var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.serialize((Component)var1);
   }
}
