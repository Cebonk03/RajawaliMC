package net.minecraft.server.packs.repository;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

// $VF: synthetic class
final class BuiltInPackSource$$Lambda implements BiConsumer {
   private final Consumer arg$1;

   private BuiltInPackSource$$Lambda(Consumer var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      BuiltInPackSource.lambda$listBundledPacks$0(this.arg$1, (String)var1, (Function)var2);
   }
}
