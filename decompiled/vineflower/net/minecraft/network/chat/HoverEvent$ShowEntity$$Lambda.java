package net.minecraft.network.chat;

import java.util.function.Function;

// $VF: synthetic class
final class HoverEvent$ShowEntity$$Lambda implements Function {
   private HoverEvent$ShowEntity$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new HoverEvent.ShowEntity((HoverEvent.EntityTooltipInfo)var1);
   }
}
