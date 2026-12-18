package net.minecraft.network.chat;

import java.net.URI;
import java.util.function.Function;

// $VF: synthetic class
final class ClickEvent$OpenUrl$$Lambda implements Function {
   private ClickEvent$OpenUrl$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new ClickEvent.OpenUrl((URI)var1);
   }
}
