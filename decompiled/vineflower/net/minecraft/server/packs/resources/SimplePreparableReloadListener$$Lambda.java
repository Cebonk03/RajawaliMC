package net.minecraft.server.packs.resources;

import java.util.function.Consumer;

// $VF: synthetic class
final class SimplePreparableReloadListener$$Lambda implements Consumer {
   private final SimplePreparableReloadListener arg$1;
   private final ResourceManager arg$2;

   private SimplePreparableReloadListener$$Lambda(SimplePreparableReloadListener var1, ResourceManager var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.lambda$reload$1(this.arg$2, var1);
   }
}
