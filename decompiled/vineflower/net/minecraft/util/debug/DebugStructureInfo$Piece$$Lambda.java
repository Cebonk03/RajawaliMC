package net.minecraft.util.debug;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

// $VF: synthetic class
final class DebugStructureInfo$Piece$$Lambda implements BiFunction {
   private DebugStructureInfo$Piece$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new DebugStructureInfo.Piece((BoundingBox)var1, (Boolean)var2);
   }
}
