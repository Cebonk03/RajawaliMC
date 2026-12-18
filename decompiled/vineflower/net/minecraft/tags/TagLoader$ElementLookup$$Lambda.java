package net.minecraft.tags;

import java.util.Optional;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class TagLoader$ElementLookup$$Lambda implements TagLoader.ElementLookup {
   private final HolderGetter arg$1;
   private final WritableRegistry arg$2;

   private TagLoader$ElementLookup$$Lambda(HolderGetter var1, WritableRegistry var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Optional get(Identifier var1, boolean var2) {
      return TagLoader.ElementLookup.lambda$fromWritableRegistry$1(this.arg$1, this.arg$2, var1, var2);
   }
}
