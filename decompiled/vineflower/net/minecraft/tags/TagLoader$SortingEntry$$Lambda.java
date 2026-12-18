package net.minecraft.tags;

import java.util.function.Consumer;

// $VF: synthetic class
final class TagLoader$SortingEntry$$Lambda implements Consumer {
   private final Consumer arg$1;

   private TagLoader$SortingEntry$$Lambda(Consumer var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      TagLoader.SortingEntry.lambda$visitOptionalDependencies$1(this.arg$1, (TagLoader.EntryWithSource)var1);
   }
}
