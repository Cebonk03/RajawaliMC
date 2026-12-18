package net.kyori.adventure.text.minimessage;

import java.util.function.UnaryOperator;
import net.kyori.adventure.text.Component;

// $VF: synthetic class
final class MiniMessageImpl$$Lambda implements UnaryOperator {
   private MiniMessageImpl$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Component)var1).compact();
   }
}
