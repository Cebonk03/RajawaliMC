package net.minecraft.server;

import com.google.common.collect.ImmutableMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class ServerFunctionLibrary$$Lambda implements BiConsumer {
   private final ImmutableMap.Builder arg$1;

   private ServerFunctionLibrary$$Lambda(ImmutableMap.Builder var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      ServerFunctionLibrary.lambda$reload$7(this.arg$1, (Identifier)var1, (CompletableFuture)var2);
   }
}
