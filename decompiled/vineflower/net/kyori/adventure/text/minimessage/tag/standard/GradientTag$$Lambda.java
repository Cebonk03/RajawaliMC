package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.Function;
import net.kyori.adventure.text.Component;

// $VF: synthetic class
final class GradientTag$$Lambda implements Function {
   private GradientTag$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return AbstractColorChangingTag.claimComponent((Component)var1);
   }
}
