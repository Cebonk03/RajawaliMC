package net.minecraft.advancements;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class AdvancementTree$$Lambda implements Function {
   private final Map arg$1;

   private AdvancementTree$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.get((Identifier)var1);
   }
}
