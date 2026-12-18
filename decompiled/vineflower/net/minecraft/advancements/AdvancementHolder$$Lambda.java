package net.minecraft.advancements;

import java.util.function.BiFunction;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class AdvancementHolder$$Lambda implements BiFunction {
   private AdvancementHolder$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new AdvancementHolder((Identifier)var1, (Advancement)var2);
   }
}
