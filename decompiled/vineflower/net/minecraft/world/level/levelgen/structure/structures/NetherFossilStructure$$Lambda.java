package net.minecraft.world.level.levelgen.structure.structures;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;

// $VF: synthetic class
final class NetherFossilStructure$$Lambda implements BiFunction {
   private NetherFossilStructure$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new NetherFossilStructure((Structure.StructureSettings)var1, (HeightProvider)var2);
   }
}
