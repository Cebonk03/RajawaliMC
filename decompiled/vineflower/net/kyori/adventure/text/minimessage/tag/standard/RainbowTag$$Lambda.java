package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.Function;
import net.kyori.adventure.text.Component;

// $VF: synthetic class
final class RainbowTag$$Lambda implements Function {
   private RainbowTag$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return AbstractColorChangingTag.claimComponent((Component)var1);
   }
}
