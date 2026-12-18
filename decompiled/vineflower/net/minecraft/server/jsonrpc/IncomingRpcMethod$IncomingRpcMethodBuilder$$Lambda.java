package net.minecraft.server.jsonrpc;

import java.util.function.Function;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.jsonrpc.methods.ClientInfo;

// $VF: synthetic class
final class IncomingRpcMethod$IncomingRpcMethodBuilder$$Lambda implements IncomingRpcMethod.ParameterlessRpcMethodFunction {
   private final Function arg$1;

   private IncomingRpcMethod$IncomingRpcMethodBuilder$$Lambda(Function var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(MinecraftApi var1, ClientInfo var2) {
      return IncomingRpcMethod.IncomingRpcMethodBuilder.lambda$new$0(this.arg$1, var1, var2);
   }
}
