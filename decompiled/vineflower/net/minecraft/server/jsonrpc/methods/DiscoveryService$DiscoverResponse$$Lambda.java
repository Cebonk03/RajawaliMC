package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.server.jsonrpc.api.MethodInfo;

// $VF: synthetic class
final class DiscoveryService$DiscoverResponse$$Lambda implements Function4 {
   private DiscoveryService$DiscoverResponse$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new DiscoveryService.DiscoverResponse(
         (String)var1, (DiscoveryService.DiscoverInfo)var2, (List<MethodInfo.Named<?, ?>>)var3, (DiscoveryService.DiscoverComponents)var4
      );
   }
}
