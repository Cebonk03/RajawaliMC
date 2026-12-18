package net.minecraft.world.level.levelgen.structure.placement;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.StructureSet;

// $VF: synthetic class
final class StructurePlacement$ExclusionZone$$Lambda implements BiFunction {
   private StructurePlacement$ExclusionZone$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new StructurePlacement.ExclusionZone((Holder<StructureSet>)var1, (Integer)var2);
   }
}
