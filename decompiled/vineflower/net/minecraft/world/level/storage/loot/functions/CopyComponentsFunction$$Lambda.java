package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponentType;

// $VF: synthetic class
final class CopyComponentsFunction$$Lambda implements Predicate {
   private final List arg$1;

   private CopyComponentsFunction$$Lambda(List var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.contains((DataComponentType)var1);
   }
}
