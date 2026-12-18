package net.minecraft.world.item.enchantment.effects;

import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.EntityType;

// $VF: synthetic class
final class SummonEntityEffect$$Lambda implements BiFunction {
   private SummonEntityEffect$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SummonEntityEffect((HolderSet<EntityType<?>>)var1, (Boolean)var2);
   }
}
