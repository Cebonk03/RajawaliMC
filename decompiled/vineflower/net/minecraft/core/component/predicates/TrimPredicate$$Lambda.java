package net.minecraft.core.component.predicates;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;

// $VF: synthetic class
final class TrimPredicate$$Lambda implements BiFunction {
   private TrimPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new TrimPredicate((Optional<HolderSet<TrimMaterial>>)var1, (Optional<HolderSet<TrimPattern>>)var2);
   }
}
