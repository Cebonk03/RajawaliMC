package net.minecraft.world.item.crafting.display;

import java.util.function.Function;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

// $VF: synthetic class
final class SlotDisplay$TagSlotDisplay$$Lambda implements Function {
   private SlotDisplay$TagSlotDisplay$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new SlotDisplay.TagSlotDisplay((TagKey<Item>)var1);
   }
}
