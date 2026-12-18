package net.minecraft.gametest.framework;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class TestFunctionLoader$$Lambda implements BiConsumer {
   private final Registry arg$1;

   private TestFunctionLoader$$Lambda(Registry var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      TestFunctionLoader.lambda$runLoaders$0(this.arg$1, (ResourceKey)var1, (Consumer)var2);
   }
}
