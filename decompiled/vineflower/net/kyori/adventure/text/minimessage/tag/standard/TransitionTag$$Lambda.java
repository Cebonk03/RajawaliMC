package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.BiFunction;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;

// $VF: synthetic class
final class TransitionTag$$Lambda implements BiFunction {
   private TransitionTag$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return TransitionTag.create((ArgumentQueue)var1, (Context)var2);
   }
}
