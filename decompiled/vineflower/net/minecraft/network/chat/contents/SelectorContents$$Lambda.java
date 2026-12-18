package net.minecraft.network.chat.contents;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.commands.arguments.selector.SelectorPattern;
import net.minecraft.network.chat.Component;

// $VF: synthetic class
final class SelectorContents$$Lambda implements BiFunction {
   private SelectorContents$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SelectorContents((SelectorPattern)var1, (Optional<Component>)var2);
   }
}
