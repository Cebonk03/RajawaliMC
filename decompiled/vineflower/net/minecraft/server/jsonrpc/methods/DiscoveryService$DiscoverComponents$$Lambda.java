package net.minecraft.server.jsonrpc.methods;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.server.jsonrpc.api.Schema;

// $VF: synthetic class
final class DiscoveryService$DiscoverComponents$$Lambda implements Function {
   private DiscoveryService$DiscoverComponents$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new DiscoveryService.DiscoverComponents((Map<String, Schema<?>>)var1);
   }
}
