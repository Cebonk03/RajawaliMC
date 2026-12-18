package net.minecraft.world.level.levelgen.structure;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

// $VF: synthetic class
final class StructureSet$$Lambda implements BiFunction {
   private StructureSet$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new StructureSet((List<StructureSet.StructureSelectionEntry>)var1, (StructurePlacement)var2);
   }
}
