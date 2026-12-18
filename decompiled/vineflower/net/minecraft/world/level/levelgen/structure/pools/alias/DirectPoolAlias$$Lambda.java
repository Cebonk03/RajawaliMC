package net.minecraft.world.level.levelgen.structure.pools.alias;

import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

// $VF: synthetic class
final class DirectPoolAlias$$Lambda implements BiFunction {
   private DirectPoolAlias$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new DirectPoolAlias((ResourceKey<StructureTemplatePool>)var1, (ResourceKey<StructureTemplatePool>)var2);
   }
}
