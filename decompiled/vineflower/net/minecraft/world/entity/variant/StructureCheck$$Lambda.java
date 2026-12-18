package net.minecraft.world.entity.variant;

import java.util.function.Function;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.levelgen.structure.Structure;

// $VF: synthetic class
final class StructureCheck$$Lambda implements Function {
   private StructureCheck$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new StructureCheck((HolderSet<Structure>)var1);
   }
}
