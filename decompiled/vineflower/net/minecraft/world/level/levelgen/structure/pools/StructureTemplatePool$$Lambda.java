package net.minecraft.world.level.levelgen.structure.pools;

import java.util.function.Consumer;
import net.minecraft.resources.RegistryFileCodec;
import org.apache.commons.lang3.mutable.MutableObject;

// $VF: synthetic class
final class StructureTemplatePool$$Lambda implements Consumer {
   private final MutableObject arg$1;

   private StructureTemplatePool$$Lambda(MutableObject var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.setValue((RegistryFileCodec)var1);
   }
}
