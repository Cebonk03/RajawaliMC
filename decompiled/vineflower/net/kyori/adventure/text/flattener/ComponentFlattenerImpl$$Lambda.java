package net.kyori.adventure.text.flattener;

import java.util.function.Function;
import net.kyori.adventure.text.TextComponent;

// $VF: synthetic class
final class ComponentFlattenerImpl$$Lambda implements Function {
   private ComponentFlattenerImpl$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((TextComponent)var1).content();
   }
}
