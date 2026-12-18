package net.minecraft.world.level.levelgen.structure.pools;

import java.util.function.Consumer;

// $VF: synthetic class
final class ListPoolElement$$Lambda implements Consumer {
   private final StructureTemplatePool.Projection arg$1;

   private ListPoolElement$$Lambda(StructureTemplatePool.Projection var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      ListPoolElement.lambda$setProjectionOnEachElement$5(this.arg$1, (StructurePoolElement)var1);
   }
}
