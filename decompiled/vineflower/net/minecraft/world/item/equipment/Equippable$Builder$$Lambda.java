package net.minecraft.world.item.equipment;

import java.util.function.Function;
import net.minecraft.world.entity.EntityType;

// $VF: synthetic class
final class Equippable$Builder$$Lambda implements Function {
   private Equippable$Builder$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((EntityType)var1).builtInRegistryHolder();
   }
}
