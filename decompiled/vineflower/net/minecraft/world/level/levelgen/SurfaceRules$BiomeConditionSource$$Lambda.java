package net.minecraft.world.level.levelgen;

import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class SurfaceRules$BiomeConditionSource$$Lambda implements Predicate {
   private final Set arg$1;

   private SurfaceRules$BiomeConditionSource$$Lambda(Set var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.contains((ResourceKey)var1);
   }
}
