package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.Supplier;

// $VF: synthetic class
final class StructureTemplateManager$$Lambda implements Supplier {
   private final StructureTemplateManager arg$1;

   private StructureTemplateManager$$Lambda(StructureTemplateManager var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.listResources();
   }
}
