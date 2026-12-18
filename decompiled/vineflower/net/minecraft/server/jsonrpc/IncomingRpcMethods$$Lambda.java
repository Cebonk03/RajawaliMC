package net.minecraft.server.jsonrpc;

import java.util.function.Function;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;

// $VF: synthetic class
final class IncomingRpcMethods$$Lambda implements Function {
   private IncomingRpcMethods$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return IncomingRpcMethods.lambda$bootstrap$0((MinecraftApi)var1);
   }
}
