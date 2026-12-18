package net.minecraft.world.level.levelgen.structure.structures;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.structure.Structure;

// $VF: synthetic class
final class RuinedPortalStructure$$Lambda implements BiFunction {
   private RuinedPortalStructure$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new RuinedPortalStructure((Structure.StructureSettings)var1, (List<RuinedPortalStructure.Setup>)var2);
   }
}
