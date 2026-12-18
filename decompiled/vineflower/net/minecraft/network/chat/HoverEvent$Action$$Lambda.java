package net.minecraft.network.chat;

import java.util.function.Function;

// $VF: synthetic class
final class HoverEvent$Action$$Lambda implements Function {
   private HoverEvent$Action$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return HoverEvent.Action.filterForSerialization((HoverEvent.Action)var1);
   }
}
