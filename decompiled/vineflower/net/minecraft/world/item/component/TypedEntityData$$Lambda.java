package net.minecraft.world.item.component;

import java.util.function.BiFunction;
import net.minecraft.nbt.CompoundTag;

// $VF: synthetic class
final class TypedEntityData$$Lambda implements BiFunction {
   private TypedEntityData$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new TypedEntityData<>(var1, (CompoundTag)var2);
   }
}
