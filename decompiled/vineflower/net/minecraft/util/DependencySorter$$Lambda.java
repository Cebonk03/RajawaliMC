package net.minecraft.util;

import com.google.common.collect.Multimap;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

// $VF: synthetic class
final class DependencySorter$$Lambda implements Consumer {
   private final DependencySorter arg$1;
   private final Multimap arg$2;
   private final Set arg$3;
   private final BiConsumer arg$4;

   private DependencySorter$$Lambda(DependencySorter var1, Multimap var2, Set var3, BiConsumer var4) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.lambda$visitDependenciesAndElement$0(this.arg$2, this.arg$3, this.arg$4, var1);
   }
}
