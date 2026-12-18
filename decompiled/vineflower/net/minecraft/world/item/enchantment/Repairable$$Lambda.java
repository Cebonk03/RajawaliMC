package net.minecraft.world.item.enchantment;

import java.util.function.Function;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.Item;

// $VF: synthetic class
final class Repairable$$Lambda implements Function {
   private Repairable$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new Repairable((HolderSet<Item>)var1);
   }
}
