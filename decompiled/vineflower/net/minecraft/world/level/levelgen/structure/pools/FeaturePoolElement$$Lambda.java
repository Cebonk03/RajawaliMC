package net.minecraft.world.level.levelgen.structure.pools;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

// $VF: synthetic class
final class FeaturePoolElement$$Lambda implements BiFunction {
   private FeaturePoolElement$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new FeaturePoolElement((Holder<PlacedFeature>)var1, (StructureTemplatePool.Projection)var2);
   }
}
