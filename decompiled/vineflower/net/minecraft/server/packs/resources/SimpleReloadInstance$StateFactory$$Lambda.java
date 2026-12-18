package net.minecraft.server.packs.resources;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

// $VF: synthetic class
final class SimpleReloadInstance$StateFactory$$Lambda implements SimpleReloadInstance.StateFactory {
   private SimpleReloadInstance$StateFactory$$Lambda() {
   }

   @Override
   public CompletableFuture create(
      PreparableReloadListener.SharedState var1, PreparableReloadListener.PreparationBarrier var2, PreparableReloadListener var3, Executor var4, Executor var5
   ) {
      return SimpleReloadInstance.StateFactory.lambda$static$0(var1, var2, var3, var4, var5);
   }
}
