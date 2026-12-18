package net.minecraft.server.jsonrpc;

import net.minecraft.server.jsonrpc.api.MethodInfo;

// $VF: synthetic class
final class OutgoingRpcMethod$$Lambda implements OutgoingRpcMethod.Factory {
   private OutgoingRpcMethod$$Lambda() {
   }

   @Override
   public OutgoingRpcMethod create(MethodInfo var1, OutgoingRpcMethod.Attributes var2) {
      return new OutgoingRpcMethod.Notification(var1, var2);
   }
}
