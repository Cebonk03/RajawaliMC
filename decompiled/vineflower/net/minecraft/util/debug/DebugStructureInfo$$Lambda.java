package net.minecraft.util.debug;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

// $VF: synthetic class
final class DebugStructureInfo$$Lambda implements BiFunction {
   private DebugStructureInfo$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new DebugStructureInfo((BoundingBox)var1, (List<DebugStructureInfo.Piece>)var2);
   }
}
