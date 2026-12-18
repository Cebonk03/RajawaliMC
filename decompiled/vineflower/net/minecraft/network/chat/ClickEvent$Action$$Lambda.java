package net.minecraft.network.chat;

import java.util.function.Function;

// $VF: synthetic class
final class ClickEvent$Action$$Lambda implements Function {
   private ClickEvent$Action$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ClickEvent.Action.filterForSerialization((ClickEvent.Action)var1);
   }
}
