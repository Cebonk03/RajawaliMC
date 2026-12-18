package net.minecraft.commands.arguments.selector.options;

import java.util.function.Predicate;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;

// $VF: synthetic class
final class EntitySelectorOptions$$Lambda implements Predicate {
   private EntitySelectorOptions$$Lambda() {
   }

   @Override
   public boolean test(Object var1) {
      return EntitySelectorOptions.lambda$bootStrap$65((EntitySelectorParser)var1);
   }
}
