package net.minecraft.world.item.crafting.display;

import java.util.function.Function;

// $VF: synthetic class
final class SlotDisplay$$Lambda implements Function {
   private SlotDisplay$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((SlotDisplay.Type)var1).streamCodec();
   }
}
