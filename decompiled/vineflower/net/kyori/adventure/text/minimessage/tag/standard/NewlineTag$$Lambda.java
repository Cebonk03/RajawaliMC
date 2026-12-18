package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.Function;
import net.kyori.adventure.text.Component;

// $VF: synthetic class
final class NewlineTag$$Lambda implements Function {
   private NewlineTag$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return NewlineTag.claimComponent((Component)var1);
   }
}
