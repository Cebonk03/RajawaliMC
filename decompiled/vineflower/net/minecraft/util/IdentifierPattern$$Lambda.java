package net.minecraft.util;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.regex.Pattern;

// $VF: synthetic class
final class IdentifierPattern$$Lambda implements BiFunction {
   private IdentifierPattern$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new IdentifierPattern((Optional<Pattern>)var1, (Optional<Pattern>)var2);
   }
}
