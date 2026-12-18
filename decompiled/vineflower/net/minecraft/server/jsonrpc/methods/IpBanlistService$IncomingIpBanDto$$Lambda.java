package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function5;
import java.time.Instant;
import java.util.Optional;
import net.minecraft.server.jsonrpc.api.PlayerDto;

// $VF: synthetic class
final class IpBanlistService$IncomingIpBanDto$$Lambda implements Function5 {
   private IpBanlistService$IncomingIpBanDto$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new IpBanlistService.IncomingIpBanDto(
         (Optional<PlayerDto>)var1, (Optional<String>)var2, (Optional<String>)var3, (Optional<String>)var4, (Optional<Instant>)var5
      );
   }
}
