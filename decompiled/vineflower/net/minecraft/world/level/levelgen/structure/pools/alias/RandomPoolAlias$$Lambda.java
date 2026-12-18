package net.minecraft.world.level.levelgen.structure.pools.alias;

import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

// $VF: synthetic class
final class RandomPoolAlias$$Lambda implements BiFunction {
   private RandomPoolAlias$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new RandomPoolAlias((ResourceKey<StructureTemplatePool>)var1, (WeightedList<ResourceKey<StructureTemplatePool>>)var2);
   }
}
