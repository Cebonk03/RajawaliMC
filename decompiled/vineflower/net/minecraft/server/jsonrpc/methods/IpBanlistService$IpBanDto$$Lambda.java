package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function4;
import java.time.Instant;
import java.util.Optional;

// $VF: synthetic class
final class IpBanlistService$IpBanDto$$Lambda implements Function4 {
   private IpBanlistService$IpBanDto$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new IpBanlistService.IpBanDto((String)var1, (Optional<String>)var2, (Optional<String>)var3, (Optional<Instant>)var4);
   }
}
