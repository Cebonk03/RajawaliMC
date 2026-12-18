package net.minecraft.network.chat;

import java.util.List;
import java.util.function.Function;

// $VF: synthetic class
final class ComponentSerialization$$Lambda implements Function {
   private ComponentSerialization$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ComponentSerialization.createFromList((List<Component>)var1);
   }
}
