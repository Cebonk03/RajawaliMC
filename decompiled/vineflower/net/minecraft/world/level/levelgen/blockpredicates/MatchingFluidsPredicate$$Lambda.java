package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.material.Fluid;

// $VF: synthetic class
final class MatchingFluidsPredicate$$Lambda implements BiFunction {
   private MatchingFluidsPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new MatchingFluidsPredicate((Vec3i)var1, (HolderSet<Fluid>)var2);
   }
}
