package net.kyori.adventure.text.minimessage;

import java.util.function.Predicate;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

// $VF: synthetic class
final class MiniMessageParser$$Lambda implements Predicate {
   private final TagResolver arg$1;

   private MiniMessageParser$$Lambda(TagResolver var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return MiniMessageParser.lambda$parseToTree$4(this.arg$1, (String)var1);
   }
}
