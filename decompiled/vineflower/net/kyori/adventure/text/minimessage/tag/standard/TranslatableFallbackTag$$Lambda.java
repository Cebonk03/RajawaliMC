package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.Function;
import net.kyori.adventure.text.Component;

// $VF: synthetic class
final class TranslatableFallbackTag$$Lambda implements Function {
   private TranslatableFallbackTag$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return TranslatableFallbackTag.claim((Component)var1);
   }
}
