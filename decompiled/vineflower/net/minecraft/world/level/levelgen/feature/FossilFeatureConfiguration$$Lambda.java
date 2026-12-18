package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;

// $VF: synthetic class
final class FossilFeatureConfiguration$$Lambda implements Function5 {
   private FossilFeatureConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new FossilFeatureConfiguration(
         (List<Identifier>)var1, (List<Identifier>)var2, (Holder<StructureProcessorList>)var3, (Holder<StructureProcessorList>)var4, (Integer)var5
      );
   }
}
