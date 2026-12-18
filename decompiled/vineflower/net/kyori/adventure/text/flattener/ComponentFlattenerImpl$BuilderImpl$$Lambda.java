package net.kyori.adventure.text.flattener;

import java.util.function.Consumer;
import net.kyori.adventure.text.Component;

// $VF: synthetic class
final class ComponentFlattenerImpl$BuilderImpl$$Lambda implements Consumer {
   private final ComponentFlattenerImpl arg$1;
   private final FlattenerListener arg$2;
   private final int arg$3;
   private final int arg$4;

   private ComponentFlattenerImpl$BuilderImpl$$Lambda(ComponentFlattenerImpl var1, FlattenerListener var2, int var3, int var4) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
   }

   @Override
   public void accept(Object var1) {
      ComponentFlattenerImpl.BuilderImpl.lambda$complexMapper$1(this.arg$1, this.arg$2, this.arg$3, this.arg$4, (Component)var1);
   }
}
