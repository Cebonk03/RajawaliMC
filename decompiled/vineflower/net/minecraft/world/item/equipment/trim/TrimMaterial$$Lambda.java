package net.minecraft.world.item.equipment.trim;

import java.util.function.BiFunction;
import net.minecraft.network.chat.Component;

// $VF: synthetic class
final class TrimMaterial$$Lambda implements BiFunction {
   private TrimMaterial$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new TrimMaterial((MaterialAssetGroup)var1, (Component)var2);
   }
}
