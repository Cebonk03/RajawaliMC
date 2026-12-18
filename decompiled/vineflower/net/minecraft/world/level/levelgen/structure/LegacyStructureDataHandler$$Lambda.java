package net.minecraft.world.level.levelgen.structure;

import com.mojang.datafixers.DataFixer;
import java.util.List;
import java.util.function.Supplier;

// $VF: synthetic class
final class LegacyStructureDataHandler$$Lambda implements Supplier {
   private final Supplier arg$1;
   private final List arg$2;
   private final DataFixer arg$3;

   private LegacyStructureDataHandler$$Lambda(Supplier var1, List var2, DataFixer var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object get() {
      return LegacyStructureDataHandler.lambda$getLegacyTagFixer$11(this.arg$1, this.arg$2, this.arg$3);
   }
}
